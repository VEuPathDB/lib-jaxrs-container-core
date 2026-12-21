package org.veupathdb.lib.container.jaxrs.view.error

class TooEarlyError @JvmOverloads constructor(
  message: String = "target resource is not yet ready"
): BasicError(ErrorStatus.Conflict, message)