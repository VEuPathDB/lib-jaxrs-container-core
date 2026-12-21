package org.veupathdb.lib.container.jaxrs.providers

import jakarta.ws.rs.core.Request
import org.glassfish.jersey.server.ContainerRequest
import org.veupathdb.lib.container.jaxrs.utils.RequestKeys

object RequestIdProvider {
  @JvmStatic
  fun getRequestId(req: Request): String? =
    (req as? ContainerRequest)
      ?.getProperty(RequestKeys.REQUEST_ID) as String?
}
