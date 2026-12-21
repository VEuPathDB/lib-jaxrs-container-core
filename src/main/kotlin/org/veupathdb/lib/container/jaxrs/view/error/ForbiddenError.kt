package org.veupathdb.lib.container.jaxrs.view.error

class ForbiddenError @JvmOverloads constructor(
  message: String = "request forbidden",
): BasicError(ErrorStatus.Forbidden, message)