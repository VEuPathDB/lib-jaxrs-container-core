package org.veupathdb.lib.container.jaxrs.server.ext

import jakarta.ws.rs.ClientErrorException
import org.veupathdb.lib.container.jaxrs.view.error.ErrorStatus
import org.veupathdb.lib.container.jaxrs.view.error.FailedDependencyError
import org.veupathdb.lib.container.jaxrs.view.error.RestApiError

class FailedDependencyException: ClientErrorException, MappableException {
  companion object {
    inline val HttpStatus: Int
      get() = ErrorStatus.FailedDependency.code

    private const val DefaultMessage = "required dependency failed: "
  }

  val dependency: String

  constructor(dependency: String): super(DefaultMessage + dependency, HttpStatus) {
    this.dependency = dependency
  }

  constructor(dependency: String, message: String): super(message, HttpStatus) {
    this.dependency = dependency
  }

  constructor(dependency: String, cause: Throwable): super(DefaultMessage + dependency, HttpStatus, cause) {
    this.dependency = dependency
  }

  constructor(
    dependency: String,
    message: String,
    cause: Throwable,
  ): super(message, HttpStatus, cause) {
    this.dependency = dependency
  }

  override fun toSerializableError(): RestApiError =
    FailedDependencyError(message!!, dependency)
}
