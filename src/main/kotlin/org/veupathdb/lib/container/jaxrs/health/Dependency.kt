package org.veupathdb.lib.container.jaxrs.health

import java.lang.AutoCloseable

/**
 * Service Dependency
 *
 *
 * A wrapper for anything the server depends on to be considered in a "healthy"
 * state.
 */
interface Dependency: AutoCloseable {
  enum class Status {
    ONLINE, UNKNOWN, OFFLINE
  }

  /**
   * Get the unique name of this dependency
   */
  val name: String

  /**
   * Test the resource availability
   */
  fun test(): TestResult

  @JvmRecord
  data class TestResult @JvmOverloads constructor(
    val dependency: Dependency,
    val reachable: Boolean,
    val status: Status,
    val additionalInfo: Map<String, Any?> = emptyMap(),
  )
}
