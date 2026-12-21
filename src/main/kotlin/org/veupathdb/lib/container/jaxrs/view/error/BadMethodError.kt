package org.veupathdb.lib.container.jaxrs.view.error

class BadMethodError @JvmOverloads constructor(
  message: String = "disallowed request method"
): BasicError(ErrorStatus.BadMethod, message)