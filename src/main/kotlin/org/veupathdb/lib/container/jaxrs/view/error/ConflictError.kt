package org.veupathdb.lib.container.jaxrs.view.error

class ConflictError(message: String): BasicError(ErrorStatus.Conflict, message)