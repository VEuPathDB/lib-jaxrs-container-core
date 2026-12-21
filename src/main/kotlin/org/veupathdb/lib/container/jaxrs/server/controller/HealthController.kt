package org.veupathdb.lib.container.jaxrs.server.controller

import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import org.veupathdb.lib.container.jaxrs.health.Dependency.Status
import org.veupathdb.lib.container.jaxrs.health.ServerStatus
import org.veupathdb.lib.container.jaxrs.providers.DependencyProvider
import org.veupathdb.lib.container.jaxrs.utils.currentThreadCount
import org.veupathdb.lib.container.jaxrs.view.health.DependencyHealth
import org.veupathdb.lib.container.jaxrs.view.health.ServiceHealth
import org.veupathdb.lib.container.jaxrs.view.health.ServiceInfo
import java.lang.management.ManagementFactory

@Path("/health")
class HealthController {

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  fun getHealth(): ServiceHealth =
    ServiceHealth(
      status = ServerStatus.Healthy,
      info = ServiceInfo(
        threads = currentThreadCount(),
        uptimeMillis = ManagementFactory.getRuntimeMXBean().uptime,
      )
    ).also { out ->
      val results = DependencyProvider.testDependencies()

      results.firstOrNull { it.status != Status.ONLINE }
        ?.also { out.status = ServerStatus.Unhealthy }

      out.dependencies = results.map(::DependencyHealth)
    }
}
