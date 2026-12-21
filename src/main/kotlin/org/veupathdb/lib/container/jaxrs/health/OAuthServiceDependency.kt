package org.veupathdb.lib.container.jaxrs.health

import java.net.URI

class OAuthServiceDependency(url: String, port: Int): ServiceDependency(
  "OAuth Server",
  URI.create(url).host,
  port
) {
  override fun serviceTest(): Dependency.TestResult {
    // If we got here then the service is at least listening on the HTTPS
    // port.  Additional testing may be required to validate that the
    // server is actually behaving itself.
    return Dependency.TestResult(this, true, Dependency.Status.ONLINE)
  }
}
