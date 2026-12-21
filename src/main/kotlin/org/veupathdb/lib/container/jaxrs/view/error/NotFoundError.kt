package org.veupathdb.lib.container.jaxrs.view.error

class NotFoundError @JvmOverloads constructor(
  message: String = "requested resource was not found"
): BasicError(ErrorStatus.NotFound, message)