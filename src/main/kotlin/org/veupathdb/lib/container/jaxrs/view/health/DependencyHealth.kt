package org.veupathdb.lib.container.jaxrs.view.health

import com.fasterxml.jackson.annotation.JsonAnyGetter
import com.fasterxml.jackson.annotation.JsonGetter
import org.veupathdb.lib.container.jaxrs.health.Dependency
import java.util.Locale

class DependencyHealth(private val result: Dependency.TestResult) {
  @get:JsonGetter
  val name: String
    get() = result.dependency.name

  @get:JsonGetter
  val isReachable: Boolean
    get() = result.reachable

  @get:JsonGetter
  val status: String
    get() = result.status.name.lowercase(Locale.getDefault())

  @get:JsonAnyGetter
  val extraFields: Map<String, Any?>
    get() = result.additionalInfo
}
