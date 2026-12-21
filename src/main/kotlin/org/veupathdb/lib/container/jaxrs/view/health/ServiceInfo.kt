package org.veupathdb.lib.container.jaxrs.view.health

import com.fasterxml.jackson.annotation.JsonGetter
import kotlin.time.Duration.Companion.milliseconds

data class ServiceInfo @JvmOverloads constructor(
  @get:JsonGetter
  var threads: Int = 0,

  @get:JsonGetter
  var uptimeMillis: Long = 0,
) {
  @JsonGetter
  fun getUptime(): String = uptimeMillis.milliseconds.toString()
}
