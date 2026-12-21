package org.veupathdb.lib.container.jaxrs.view.error

import com.fasterxml.jackson.annotation.JsonValue

enum class ErrorStatus(val value: String, val code: Int) {
  BadRequest("bad-request", 400),
  Unauthorized("unauthorized", 401),
  Forbidden("forbidden", 403),
  NotFound("not-found", 404),
  BadMethod("method-not-allowed", 405),
  Conflict("conflict", 409),
  Gone("gone", 410),
  UnsupportedMediaType("unsupported-content-type", 415),
  Teapot("I'm a teapot.", 418),
  UnprocessableEntity("invalid-input", 422),
  FailedDependency("failed-dependency", 424),
  TooEarly("too-early", 425),
  ServerError("server-error", 500);

  @JsonValue
  override fun toString(): String {
    return value
  }
}
