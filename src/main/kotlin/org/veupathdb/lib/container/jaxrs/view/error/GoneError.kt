package org.veupathdb.lib.container.jaxrs.view.error

class GoneError @JvmOverloads constructor(
  message: String = "requested resource is no longer available"
): BasicError(ErrorStatus.Gone, message)