package org.veupathdb.lib.container.jaxrs.health

import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Service Dependency
 *
 * A dependency wrapper for an external HTTP service.
 *
 * Implementations of this wrapper provide the specifics of how to check the
 * health status of the external service.
 */
abstract class ServiceDependency(
  name: String,
  val url: String,
  val port: Int,
): ExternalDependency(name) {
  private val log: Logger = LoggerFactory.getLogger(javaClass)

  override fun test(): Dependency.TestResult {
    log.info("Checking dependency health for external service {}", name)

    if (!pinger.isReachable(url, port))
      return Dependency.TestResult(this, false, Dependency.Status.UNKNOWN)

    return serviceTest()
  }

  protected abstract fun serviceTest(): Dependency.TestResult

  override fun close() {}
}
