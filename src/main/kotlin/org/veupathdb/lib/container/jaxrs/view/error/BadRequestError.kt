package org.veupathdb.lib.container.jaxrs.view.error

class BadRequestError(message: String): BasicError(ErrorStatus.BadRequest, message)