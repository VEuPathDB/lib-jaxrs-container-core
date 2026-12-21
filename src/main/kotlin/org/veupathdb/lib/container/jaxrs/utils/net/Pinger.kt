package org.veupathdb.lib.container.jaxrs.utils.net

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.IOException
import java.net.Socket

open class Pinger {
  private val log: Logger = LoggerFactory.getLogger(Pinger::class.java)

  fun isReachable(addr: String, port: Int): Boolean {
    log.debug("Pinging {}:{}", addr, port)

    try {
      Socket(addr, port).use { sock ->
        sock.setSoTimeout(3000)
        sock.setTcpNoDelay(true)
        sock.getOutputStream().flush()
        return true
      }
    } catch (e: IOException) {
      log.info("Ping failed for {}:{}", addr, port)
      log.debug("Ping Exception:", e)
      return false
    }
  }
}
