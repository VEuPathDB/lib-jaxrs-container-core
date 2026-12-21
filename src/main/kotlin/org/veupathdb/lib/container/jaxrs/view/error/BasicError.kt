package org.veupathdb.lib.container.jaxrs.view.error

import com.fasterxml.jackson.annotation.JsonGetter

/**
 * Aligns with the base type as defined in the shared REST API error RAML:
 * https://github.com/VEuPathDB/docs-api-schema/blob/master/libraries/errors.raml
 */
open class BasicError(
  @get:JsonGetter("status")
  override val status: ErrorStatus,
  @get:JsonGetter("message")
  override val message: String,
): RestApiError

