package org.veupathdb.lib.container.jaxrs.server.middleware

import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter

/**
 * CORS Header Filter
 *
 * Appends CORS headers to server responses indicating to the client that this
 * server accepts cross origin requests.
 */
class CorsFilter: ContainerResponseFilter {
  private companion object {
    val CORS_HEADERS = arrayOf(
      "Access-Control-Allow-Origin" to "*",
      "Access-Control-Allow-Headers" to "*",
      "Access-Control-Allow-Credentials" to "true",
      "Access-Control-Allow-Methods" to "*",
    )
  }

  override fun filter(req: ContainerRequestContext, res: ContainerResponseContext) {
    for ([header, value] in CORS_HEADERS)
      res.headers.add(header, value)
  }
}
