package org.veupathdb.lib.container.jaxrs.server.ext

import jakarta.ws.rs.ClientErrorException
import org.veupathdb.lib.container.jaxrs.view.error.ErrorStatus
import org.veupathdb.lib.container.jaxrs.view.error.RestApiError
import org.veupathdb.lib.container.jaxrs.view.error.TooEarlyError

class TooEarlyException: ClientErrorException, MappableException {
  companion object {
    inline val HttpStatus: Int
      get() = ErrorStatus.TooEarly.code
  }

  constructor(message: String): super(message, HttpStatus)
  constructor(cause: Throwable): super(HttpStatus, cause)
  constructor(message: String, cause: Throwable): super(message, HttpStatus, cause)

  override fun toSerializableError(): RestApiError =
    message?.let(::TooEarlyError) ?: TooEarlyError()
}