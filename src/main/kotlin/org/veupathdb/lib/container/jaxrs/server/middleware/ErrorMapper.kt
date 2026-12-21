package org.veupathdb.lib.container.jaxrs.server.middleware

import io.prometheus.client.Counter
import jakarta.annotation.Priority
import jakarta.inject.Inject
import jakarta.inject.Provider
import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.container.PreMatching
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import org.glassfish.grizzly.http.server.Request
import org.slf4j.LoggerFactory
import org.veupathdb.lib.container.jaxrs.server.ext.MappableException
import org.veupathdb.lib.container.jaxrs.utils.RequestKeys
import org.veupathdb.lib.container.jaxrs.view.error.*

@jakarta.ws.rs.ext.Provider
@PreMatching
@Priority(1)
class ErrorMapper: ExceptionMapper<Throwable> {
  private val log = LoggerFactory.getLogger(javaClass)

  /**
   * JVM Exception to output error type mappings based on response code.
   *
   * Implementing mapper functions should assume the throwable is of a type that
   * is not controlled by this library.
   */
  private val mappers: Map<Int, (Throwable) -> RestApiError> = mapOf(
    400 to { BadRequestError(it.message ?: "bad request") },
    401 to { it.message?.let(::UnauthorizedError) ?: UnauthorizedError() },
    403 to { it.message?.let(::ForbiddenError) ?: ForbiddenError() },
    404 to { it.message?.let(::NotFoundError) ?: NotFoundError() },
    405 to { it.message?.let(::BadMethodError) ?: BadMethodError() },
    409 to { ConflictError(it.message ?: "state conflict") },
    410 to { it.message?.let(::GoneError) ?: GoneError() },
    415 to { it.message?.let(::BadContentTypeError) ?: BadContentTypeError() },
    422 to { InvalidInputError(it.message ?: "request validation failed") },
    424 to { it.message?.let { FailedDependencyError("undefined", it) } ?: FailedDependencyError("undefined") },
    425 to { it.message?.let(::TooEarlyError) ?: TooEarlyError() },
    500 to this::serverError,
  )

  @Inject
  private var request: Provider<Request>? = null

  init {
    // Emit a 0 to initialize the metric so the first increase can be detected.
    INTERNAL_ERROR_COUNT.inc(0.0)
  }

  override fun toResponse(err: Throwable): Response {
    val code = (err as? WebApplicationException)?.response?.status
      ?: Response.Status.INTERNAL_SERVER_ERROR.statusCode

    if (code == Response.Status.INTERNAL_SERVER_ERROR.statusCode) {
      log.error("Caught Exception: ", err)

      // If final response is 5XX, emit a metric.
      INTERNAL_ERROR_COUNT.inc()
    } else {
      log.debug("Caught Exception: ", err)
    }

    return Response.status(code)
      .entity(
        mappers[code]?.invoke(err)
          ?: (err as? WebApplicationException ?: this.serverError(err))
      )
      .type(MediaType.APPLICATION_JSON_TYPE)
      .build()
  }

  private fun mapError(err: Throwable): RestApiError {
    if (err is MappableException)
      return err.toSerializableError()

    if (err is WebApplicationException)
      err.response?.status
        ?.let(mappers::get)
        ?.invoke(err)
        ?.also { return it }

    return serverError(err)
  }

  private fun serverError(@Suppress("UNUSED_PARAMETER") ignored: Throwable?): BasicError {
    return ServerError(
      request!!.get().getAttribute(RequestKeys.REQUEST_ID) as String,
      "unexpected server exception"
    )
  }

  companion object {
    val INTERNAL_ERROR_COUNT: Counter = Counter.build()
      .name("internal_error")
      .help("Count of internal errors when executing service endpoints.")
      .register()
  }
}
