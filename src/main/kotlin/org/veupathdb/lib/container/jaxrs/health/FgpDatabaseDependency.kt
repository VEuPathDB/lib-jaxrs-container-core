package org.veupathdb.lib.container.jaxrs.health

import org.gusdb.fgputil.db.pool.DatabaseInstance
import org.slf4j.LoggerFactory
import java.sql.SQLException

/**
 * Database Dependency
 *
 * Dependency wrapper for a database instance.
 */
class FgpDatabaseDependency(
  name: String,
  val url: String,
  val port: Int,
  val ds: DatabaseInstance,
  val testQuery: String,
): ExternalDependency(name) {
  override fun test(): Dependency.TestResult {
    // Get log here to include request context.
    val log = LoggerFactory.getLogger(javaClass)

    log.info("Checking dependency health for database {}", name)

    if (!pinger.isReachable(url, port))
      return Dependency.TestResult(this, false, Dependency.Status.UNKNOWN)

    try {
      ds.getDataSource().connection.use { con ->
        con.createStatement().use { stmt ->
          stmt.execute(testQuery)
          return Dependency.TestResult(this, true, Dependency.Status.ONLINE)
        }
      }
    } catch (e: SQLException) {
      log.warn("Health check failed for database {}", name)
      log.debug("Stacktrace", e)
      return Dependency.TestResult(this, true, Dependency.Status.UNKNOWN)
    }
  }

  override fun close() = ds.close()
}
