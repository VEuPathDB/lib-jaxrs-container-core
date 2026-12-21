package org.veupathdb.lib.container.jaxrs.server.ext

import jakarta.ws.rs.core.Response

enum class ExtStatus(
  val code: Int,
  val statusText: String,
): Response.StatusType {
  UnprocessableEntity(422, "Unprocessable Content"),
  FailedDependency(424, "Failed Dependency"),
  ;

  override fun getStatusCode() = code

  override fun getFamily(): Response.Status.Family = Response.Status.Family.CLIENT_ERROR

  override fun getReasonPhrase() = statusText
}