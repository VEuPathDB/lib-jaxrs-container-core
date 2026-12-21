package org.veupathdb.lib.container.jaxrs.view.error

import com.fasterxml.jackson.annotation.JsonGetter
import org.veupathdb.lib.container.jaxrs.server.ext.FailedDependencyException

class FailedDependencyError(
  message: String,
  @get:JsonGetter("dependency")
  val dependency: String,
): BasicError(ErrorStatus.BadRequest, message) {
  constructor(dependency: String): this(DefaultMessage, dependency)

  constructor(ex: Throwable): this(ex.message ?: DefaultMessage, "undefined")

  constructor(ex: FailedDependencyException): this(ex.message ?: DefaultMessage, ex.dependency)

  private companion object {
    const val DefaultMessage = "invalid resource dependency state"
  }
}