package org.veupathdb.lib.container.jaxrs.view.error

interface RestApiError {
  val status: ErrorStatus
  val message: String
}