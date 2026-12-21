@file:JvmName("Threads")
package org.veupathdb.lib.container.jaxrs.utils

/**
 * Get the total current active thread count.
 *
 * Note: This method cannot be tested due to the Thread and ThreadGroup
 * methods being marked as final.
 */
fun currentThreadCount(): Int {
  var group = Thread.currentThread().threadGroup

  while (true) {
    group = group.getParent() ?: break
  }

  return group.activeCount()
}
