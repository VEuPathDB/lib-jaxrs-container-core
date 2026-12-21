package org.veupathdb.lib.container.jaxrs.view.error

class UnauthorizedError @JvmOverloads constructor(
  message: String = "unauthorized"
): BasicError(ErrorStatus.Unauthorized, message)