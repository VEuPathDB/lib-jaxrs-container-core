package org.veupathdb.lib.container.jaxrs.view.error

import com.fasterxml.jackson.annotation.JsonGetter
import org.veupathdb.lib.container.jaxrs.server.ext.UnprocessableEntityException

class InvalidInputError(
  message: String,
  general: List<String>,
  byKey: Map<String, List<String>>,
): BasicError(ErrorStatus.UnprocessableEntity, message) {
  @get:JsonGetter("errors")
  val errors = ErrorInfo(general, byKey)

  constructor(): this(DefaultMessage, emptyList(), emptyMap())

  constructor(message: String): this(message, emptyList(), emptyMap())

  constructor(general: List<String>): this(DefaultMessage, general, emptyMap())

  constructor(byKey: Map<String, List<String>>): this(DefaultMessage, emptyList(), byKey)

  constructor(general: List<String>, byKey: Map<String, List<String>>): this(DefaultMessage, general, byKey)

  constructor(ex: Throwable): this(ex.message ?: DefaultMessage, emptyList(), emptyMap())

  constructor(ex: UnprocessableEntityException): this(ex.message ?: DefaultMessage, ex.general, ex.byKey)

  data class ErrorInfo(
    @get:JsonGetter("general")
    val general: List<String>,
    @get:JsonGetter("byKey")
    val byKey: Map<String, List<String>>,
  )

  private companion object {
    const val DefaultMessage = "request validation failed"
  }
}