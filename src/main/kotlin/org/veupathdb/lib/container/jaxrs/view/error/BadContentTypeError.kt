package org.veupathdb.lib.container.jaxrs.view.error

class BadContentTypeError @JvmOverloads constructor(
  message: String = "unsupported request content type"
): BasicError(ErrorStatus.UnsupportedMediaType, message)