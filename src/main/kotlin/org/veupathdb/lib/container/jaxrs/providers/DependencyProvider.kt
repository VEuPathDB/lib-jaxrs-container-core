package org.veupathdb.lib.container.jaxrs.providers

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.veupathdb.lib.container.jaxrs.errors.DuplicateDependencyException
import org.veupathdb.lib.container.jaxrs.health.Dependency
import org.veupathdb.lib.container.jaxrs.health.DependencySource
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

object DependencyProvider {
  private val log: Logger = LoggerFactory.getLogger(javaClass)

  private val lock = ReentrantReadWriteLock()

  private val dependencies = HashMap<String, Dependency>()

  private val extraDependencySources = ArrayList<DependencySource>(2)

  /**
   * Attempts to fetch a dependency by name.
   *
   * @return An option that will be empty if no dependency was found with the
   * given name.
   */
  @JvmStatic
  fun lookup(name: String) = lock.read { dependencies[name] }

  /**
   * Returns whether there is a dependency registered with the given name.
   */
  @JvmStatic
  fun has(name: String) = lock.read { name in dependencies }

  /**
   * Register a new dependency.
   */
  @JvmStatic
  fun register(dep: Dependency) = lock.write {
    val name = dep.name
    val cur = dependencies[name]

    if (cur != null && cur !== dep)
      throw DuplicateDependencyException(name)

    dependencies[name] = dep
  }

  /**
   * Removes and closes the dependency with the given name.
   *
   * If no dependency was found with the given name, this method does nothing.
   */
  @JvmStatic
  fun closeAndRemove(name: String) = lock.write {
    if (name in dependencies)
      dependencies.remove(name)!!.close()
  }

  /**
   * Registers a source of extra or ephemeral dependencies that should not or
   * cannot be registered normally.
   *
   * @param source Extra dependency source.
   */
  @JvmStatic
  fun registerDependencySource(source: DependencySource) = lock.write {
    extraDependencySources.add(source)
  }

  private fun allDepedendencies() = dependencies.values.asSequence() +
    extraDependencySources.asSequence().flatMap(DependencySource::asSequence)

  /**
   * Runs the test method on all currently registered dependencies and returns
   * a map of the test results keyed on dependency name.
   */
  @JvmStatic
  fun testDependencies(): List<Dependency.TestResult> {
    return lock.read { allDepedendencies() }
      .mapNotNull { try {
        it.test()
      } catch (e: Throwable) {
        log.error("dependency test for {} threw exception", it.name, e)
        null
      } }
      .toList()
  }

  /**
   * Attempts to shut down all dependencies currently registered.
   */
  @JvmStatic
  fun shutDown() = lock.write {
    for (dep in allDepedendencies()) {
      log.debug("closing dependency handle {}", dep.name)
      try {
        dep.close()
      } catch (e: Exception) {
        log.error("Failed to shut down dependency {}", dep.name, e)
      }
    }

    dependencies.clear()
    extraDependencySources.clear()
  }
}
