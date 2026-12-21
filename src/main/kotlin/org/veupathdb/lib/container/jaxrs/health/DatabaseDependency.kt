package org.veupathdb.lib.container.jaxrs.health

import org.slf4j.LoggerFactory
import java.io.Closeable
import java.lang.AutoCloseable
import java.sql.SQLException
import javax.sql.DataSource

open class DatabaseDependency(
  name: String,
  protected val url: String,
  protected val port: Int,
  protected val ds: DataSource,
  protected val testQuery: String,
): ExternalDependency(name) {
  override fun test(): Dependency.TestResult {
    val log = LoggerFactory.getLogger(javaClass)

    log.info("Checking dependency health for database {}", name)

    if (!pinger.isReachable(url, port))
      return Dependency.TestResult(this, false, Dependency.Status.UNKNOWN)

    try {
      ds.connection.use { con ->
        con.createStatement().use { stm ->
          stm.execute(testQuery)
          return Dependency.TestResult(this, true, Dependency.Status.ONLINE)
        }
      }
    } catch (e: SQLException) {
      log.warn("Health check failed for database {}", name)
      log.debug("Stacktrace", e)
      return Dependency.TestResult(this, true, Dependency.Status.UNKNOWN)
    }
  }

  override fun close() {
    if (ds is Closeable)
      ds.close()
    else if (ds is AutoCloseable)
      ds.close()
  }
}
