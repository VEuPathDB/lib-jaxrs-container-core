package org.veupathdb.lib.container.jaxrs.utils.db

import io.prometheus.client.Gauge
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object DBPrometheus {
  private val log: Logger = LoggerFactory.getLogger(DBPrometheus::class.java)

  private const val resolutionMillis = 5000

  private val openConnections = ArrayList<GaugeSet>(3)

  @Volatile
  private var polling = true

  // Build the polling thread now, but don't start it yet as if it is started
  // before anything is added to the `openConnections` list, it will shut down
  // immediately.
  //
  // This thread will be started when the first connection is added to the
  // `openConnections` list.
  private val pollingThread = Thread {
    while (polling) {
      openConnections.removeIf { it.db.isClosed }

      if (openConnections.isEmpty()) {
        log.info("all tracked database connections have been closed, shutting down metric collector")
        return@Thread
      }

      for ((val active, val idle, val db) in openConnections) {
        if (!db.isClosed) {
          active.set(db.getActiveCount().toDouble())
          idle.set(db.getIdleCount().toDouble())
        }
      }

      try {
        Thread.sleep(resolutionMillis.toLong())
      } catch (e: InterruptedException) {
        log.error("interrupt", e)
      }
    }
  }

  @JvmStatic
  fun register(name: String, db: DatabaseInstance) {
    openConnections.add(
      GaugeSet(
        Gauge.build()
          .name("db_active_connections_" + safeName(name))
          .help("Number of active database connections.")
          .register(),
        Gauge.build()
          .name("db_idle_connections_" + safeName(name))
          .help("Number of idle database connections.")
          .register(),
        db
      )
    )

    // If this was the first connection added to the registry, start up the
    // polling thread.
    if (openConnections.size == 1) pollingThread.start()
  }

  @JvmStatic
  @JvmOverloads
  fun shutDown(join: Boolean = false) {
    polling = false

    if (join)
      pollingThread.join()
  }

  private fun safeName(name: String): String {
    return name.replace('-', '_')
  }

  @JvmRecord
  private data class GaugeSet(val active: Gauge, val idle: Gauge, val db: DatabaseInstance)
}
