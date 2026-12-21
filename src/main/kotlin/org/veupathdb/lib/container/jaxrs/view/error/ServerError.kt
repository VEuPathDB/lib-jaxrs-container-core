package org.veupathdb.lib.container.jaxrs.view.error

import com.fasterxml.jackson.annotation.JsonGetter

class ServerError(
  message: String,
  @get:JsonGetter("requestId")
  val requestId: String,
): BasicError(ErrorStatus.ServerError, message)