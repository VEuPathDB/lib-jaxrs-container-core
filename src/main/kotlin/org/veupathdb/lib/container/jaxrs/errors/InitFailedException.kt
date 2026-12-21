package org.veupathdb.lib.container.jaxrs.errors

class InitFailedException: RuntimeException {
  constructor(message: String): super(message)

  constructor(cause: Throwable): super("Server initialization failed.", cause)
}
