package org.veupathdb.lib.container.jaxrs.health

import com.fasterxml.jackson.annotation.JsonValue
import java.util.Locale

enum class ServerStatus {
  Healthy,
  Unhealthy;

  @JsonValue
  override fun toString(): String {
    return name.lowercase(Locale.getDefault())
  }
}
