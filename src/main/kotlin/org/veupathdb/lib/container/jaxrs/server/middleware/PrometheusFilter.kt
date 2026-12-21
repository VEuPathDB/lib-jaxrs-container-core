package org.veupathdb.lib.container.jaxrs.server.middleware

import io.prometheus.client.Counter
import io.prometheus.client.Histogram
import io.prometheus.client.Histogram.Timer
import io.prometheus.client.Summary
import jakarta.annotation.Priority
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.Provider
import jakarta.ws.rs.ext.WriterInterceptor
import jakarta.ws.rs.ext.WriterInterceptorContext
import org.glassfish.jersey.server.ContainerRequest
import org.slf4j.LoggerFactory
import org.slf4j.spi.LoggingEventBuilder

/**
 * Prometheus Metrics Filter
 * <p>
 * Collects and records metrics data about HTTP requests.  Data collected by
 * this filter is exposed by the <code>/metrics</code> endpoint.
 */
@Provider
@Priority(2)
class PrometheusFilter: ContainerRequestFilter, ContainerResponseFilter, WriterInterceptor {
  companion object {
    private const val START_FORMAT = "Request start: %s %s"
    private const val END_FORMAT   = "Request end: %s %s %d"
    private const val MATCHED_URL_KEY = "jerseyMatchedUrl"
    private const val TIME_KEY = "requestTiming"
    private const val IS_ERROR_KEY = "isError"
    private const val PATH_KEY = "path"
    private const val STATUS_KEY = "status"
    private const val METHOD_KEY = "method"

    private val LOG = LoggerFactory.getLogger(javaClass)

    private val reqCount: Counter = Counter.build()
      .name("http_total_requests")
      .help("Total HTTP request count.")
      .labelNames("path", "method", "status")
      .register()

    private val failedDuringResponseStream: Counter = Counter.build()
      .name("failed_during_response_stream")
      .help("Count of HTTP requests that failed while streaming results.")
      .labelNames("path", "method")
      .register()

    private val reqTime: Histogram = Histogram.build()
      .name("http_request_duration")
      .help("Request times in milliseconds")
      .labelNames("path", "method")
      .buckets(0.005, 0.01, 0.1, 0.5, 1.0, 5.0, 10.0, Double.POSITIVE_INFINITY)
      .register()

    /**
     * Capture a few quantiles to estimate service health. Quantiles are nice for a generic framework since different
     * services will have different latency distributions. Fixed bucket sizes are difficult to choose and the same set of
     * buckets may not be useful for all services.
     */
    private val reqTimeSummary: Summary = Summary.build()
      .name("http_request_duration_quantiles")
      .help("Request times in milliseconds")
      .labelNames("path", "method")
      .quantile(0.5, 0.05)
      .quantile(0.9, 0.03)
      .quantile(0.95, 0.01)
      .register()
  }

  override fun filter(req: ContainerRequestContext) {
    val path = req.uriInfo.path
    // use trace for metrics requests to avoid log congestion
    (if (path.equals("metrics")) LOG.atTrace() else LOG.atDebug())
      .setMessage { String.format(START_FORMAT, req.method, "/$path") }
      .log()

    val pathTemplate = getPathTemplate(req)

    with(PropertyAccessor(req)) {
      matchedUrl = pathTemplate
      timer = reqTime.labels(pathTemplate, req.method).startTimer()
    }
  }

  override fun filter(req: ContainerRequestContext, res: ContainerResponseContext) {
    val hasResponseBody = res.entity != null
    val isError = res.statusInfo.family == Response.Status.Family.SERVER_ERROR

    val props = PropertyAccessor(req)

    // check to see if this response has a body; if so, defer completion logging to the WriterInterceptor method
    if (!hasResponseBody) {
      logResponse(req.uriInfo.path, res.status, req.method, isError)
      val observedDuration = props.timer.observeDuration()
      reqTimeSummary.labels(req.uriInfo.path, req.method).observe(observedDuration)
      req.removeProperty(TIME_KEY)
    } else {
      // If response body is present, set properties to be used in WriterInterceptor.
      props.path = req.uriInfo.path
      props.status = res.status
      props.method = req.method
      props.isError = isError
    }

    props.matchedUrl?.also {
      reqCount.labels(it, req.method, res.status.toString()).inc()
      // If we have a response body, we'll need to retain this key.
      if (!hasResponseBody) {
        req.removeProperty(MATCHED_URL_KEY)
      }
    }
  }

  override fun aroundWriteTo(context: WriterInterceptorContext) {
    try {
      // write the response
      context.proceed()
    } catch (e: Throwable) {
      PropertyAccessor(context)
        .also { failedDuringResponseStream.labels(it.path, it.method).inc() }
      throw e
    } finally {
      val props = PropertyAccessor(context)

      logResponse(props.path, props.status, props.method, props.isError)

      if (props.matchedUrl != null) {
        val observedDuration = props.timer.observeDuration()
        reqTimeSummary.labels(props.matchedUrl, props.method).observe(observedDuration)
        context.removeProperty(TIME_KEY)
        context.removeProperty(MATCHED_URL_KEY)
      }

      context.removeProperty(PATH_KEY)
      context.removeProperty(STATUS_KEY)
      context.removeProperty(METHOD_KEY)
      context.removeProperty(IS_ERROR_KEY)
    }
  }

  private fun logResponse(path: String, status: Int, method: String, isError: Boolean) {
    val logLine: LoggingEventBuilder

    if (isError) {
      logLine = LOG.atWarn()
    } else if (path == "metrics") {
      logLine = LOG.atTrace()
    } else {
      logLine = LOG.atDebug()
    }

    logLine.setMessage { String.format(END_FORMAT, method, "/$path", status) }
      .log()
  }

  private fun getPathTemplate(request: ContainerRequestContext): String {
    val uriTemplates = (request as ContainerRequest).uriInfo.matchedTemplates

    if (uriTemplates != null && uriTemplates.isNotEmpty()) {
      val fullPath = StringBuilder()

      for (uriTemplate in uriTemplates) {
        fullPath.insert(0, uriTemplate.template)
      }

      return fullPath.toString()
    } else {
      return "<unknown>"
    }
  }

  private class PropertyAccessor(
    private val getProp: (String) -> Any?,
    private val setProp: (String, Any?) -> Unit,
  ) {
    constructor(req: ContainerRequestContext): this(req::getProperty, req::setProperty)
    constructor(req: WriterInterceptorContext): this(req::getProperty, req::setProperty)

    var path: String
      get() = getProp(PATH_KEY) as String
      set(value) = setProp(PATH_KEY, value)

    var status: Int
      get() = getProp(STATUS_KEY) as Int
      set(value) = setProp(STATUS_KEY, value)

    var method: String
      get() = getProp(METHOD_KEY) as String
      set(value) = setProp(METHOD_KEY, value)

    var isError: Boolean
      get() = getProp(IS_ERROR_KEY) as Boolean
      set(value) = setProp(IS_ERROR_KEY, value)

    var matchedUrl: String?
      get() = getProp(MATCHED_URL_KEY) as String?
      set(value) = setProp(MATCHED_URL_KEY, value)

    var timer: Timer
      get() = getProp(TIME_KEY) as Timer
      set(value) = setProp(TIME_KEY, value)
  }
}
