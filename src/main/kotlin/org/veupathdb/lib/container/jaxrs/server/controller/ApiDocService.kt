package org.veupathdb.lib.container.jaxrs.server.controller

import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.StreamingOutput

@Path("/api")
class ApiDocService {
  @GET
  @Produces(MediaType.TEXT_HTML)
  fun getApi(): StreamingOutput = {
    out -> javaClass.getResourceAsStream("/api.html")
      .use { it!!.transferTo(out) }
  }
}
