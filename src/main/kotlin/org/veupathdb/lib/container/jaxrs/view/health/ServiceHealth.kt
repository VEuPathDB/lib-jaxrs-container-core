package org.veupathdb.lib.container.jaxrs.view.health

import com.fasterxml.jackson.annotation.JsonGetter
import org.veupathdb.lib.container.jaxrs.health.ServerStatus

data class ServiceHealth @JvmOverloads constructor(
  @get:JsonGetter
  var dependencies: List<DependencyHealth> = emptyList(),

  @get:JsonGetter
  var info: ServiceInfo? = null,

  @get:JsonGetter
  var status: ServerStatus? = null,
)
