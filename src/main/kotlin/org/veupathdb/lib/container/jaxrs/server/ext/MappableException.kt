package org.veupathdb.lib.container.jaxrs.server.ext

import org.veupathdb.lib.container.jaxrs.view.error.RestApiError

interface MappableException {
  fun toSerializableError(): RestApiError
}