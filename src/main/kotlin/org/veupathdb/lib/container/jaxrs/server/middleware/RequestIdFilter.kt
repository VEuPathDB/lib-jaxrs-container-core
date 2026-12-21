package org.veupathdb.lib.container.jaxrs.server.middleware

import com.devskiller.friendly_id.FriendlyId
import jakarta.annotation.Priority
import jakarta.inject.Inject
import jakarta.inject.Provider
import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.container.*
import jakarta.ws.rs.ext.WriterInterceptor
import jakarta.ws.rs.ext.WriterInterceptorContext
import org.glassfish.grizzly.http.server.Request
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.veupathdb.lib.container.jaxrs.Globals
import org.veupathdb.lib.container.jaxrs.utils.RequestKeys
import org.veupathdb.lib.container.jaxrs.utils.logging.LoggingVars
import java.io.IOException
import java.util.Optional

/**
 * Assigns a unique ID to each request for logging, error tracing purposes.
 */
@jakarta.ws.rs.ext.Provider
@Priority(0)
@PreMatching
class RequestIdFilter: ContainerRequestFilter, ContainerResponseFilter, WriterInterceptor {
  @Inject
  private var request: Provider<Request>? = null

  override fun filter(req: ContainerRequestContext) {
    doFilter(req, request!!.get()!!)
  }

  fun doFilter(requestCxt: ContainerRequestContext, request: Request) {
    // generate and assign request id
    val requestId = FriendlyId.createFriendlyId()
    requestCxt.setProperty(RequestKeys.REQUEST_ID, requestId)
    request.setAttribute(RequestKeys.REQUEST_ID, requestId)

    MDC.put(Globals.CONTEXT_ID, requestId)

    val traceId = Optional.ofNullable<String>(request.getHeader(Globals.TRACE_ID_HEADER))
      .orElse(FriendlyId.createFriendlyId())

    LoggingVars.setRequestThreadVars(
      requestId,
      request.session.idInternal,
      request.remoteAddr,
      traceId
    )
  }

  @Throws(IOException::class, WebApplicationException::class)
  override fun aroundWriteTo(context: WriterInterceptorContext) {
    LOG.trace("RequestIdFilter#aroundWriteTo(context)")
    try {
      // write the response
      context.proceed()
    } finally {
      removeContext()
    }
  }

  override fun filter(req: ContainerRequestContext?, res: ContainerResponseContext) {
    LOG.trace("RequestIdFilter#filter(req, res)")
    // Remove request ID from thread context only if we have no response body.
    // If we have a response body rely on aroundWriteTo to remove from thread context.
    if (!res.hasEntity()) {
      removeContext()
    }
  }

  private fun removeContext() {
    MDC.remove(Globals.CONTEXT_ID)
    LoggingVars.clear()
  }

  companion object {
    private val LOG: Logger = LoggerFactory.getLogger(RequestIdFilter::class.java)
  }
}
