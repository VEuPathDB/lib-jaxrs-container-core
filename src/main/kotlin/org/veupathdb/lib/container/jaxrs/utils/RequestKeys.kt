package org.veupathdb.lib.container.jaxrs.utils

import jakarta.ws.rs.core.HttpHeaders

object RequestKeys {
  const val REQUEST_ID: String = "request-id"
  const val ADMIN_TOKEN_HEADER: String = "admin-token"
  const val PROXIED_USER_ID_HEADER: String = "proxied-user-id"
  const val BEARER_TOKEN_HEADER: String = HttpHeaders.AUTHORIZATION
  const val BEARER_TOKEN_QUERY_PARAM: String = "access_token" // per https://www.rfc-editor.org/rfc/rfc6750#section-2.3
}
