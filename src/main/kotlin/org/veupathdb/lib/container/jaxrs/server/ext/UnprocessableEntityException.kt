package org.veupathdb.lib.container.jaxrs.server.ext

import jakarta.ws.rs.ClientErrorException
import org.veupathdb.lib.container.jaxrs.view.error.ErrorStatus
import org.veupathdb.lib.container.jaxrs.view.error.InvalidInputError
import org.veupathdb.lib.container.jaxrs.view.error.RestApiError

/**
 * Extension for the JaxRS exceptions for 422 errors.
 */
class UnprocessableEntityException(
  val general: List<String>,
  val byKey: Map<String, List<String>>,
  cause: Throwable?,
): ClientErrorException(HttpStatus, cause), MappableException {
  companion object {
    inline val HttpStatus: Int
      get() = ErrorStatus.UnprocessableEntity.code
  }

  constructor(message: String): this(listOf(message), emptyMap(), null)

  constructor(cause: Throwable): this(listOf(cause.message ?: cause.javaClass.name), emptyMap(), cause)

  constructor(message: String, cause: Throwable): this(listOf(message), emptyMap(), cause)

  constructor(general: List<String>): this(general, emptyMap(), null)

  constructor(byKey: Map<String, List<String>>): this(emptyList(), byKey, null)

  constructor(general: List<String>, byKey: Map<String, List<String>>): this(general, byKey, null)

  override fun toSerializableError(): RestApiError =
    InvalidInputError("request validation failed", general, byKey)
}
