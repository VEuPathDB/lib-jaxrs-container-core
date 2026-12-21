package org.veupathdb.lib.container.jaxrs.utils.logging

import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.core.config.ConfigurationSource
import org.apache.logging.log4j.core.config.Configurator
import org.apache.logging.log4j.core.config.yaml.YamlConfiguration
import org.veupathdb.lib.container.jaxrs.utils.logging.LoggingVars.setNonRequestThreadVars
import java.io.IOException

object Log {
  /**
   * Routes all logging through Log4J2 and applies the configuration from
   * resources.
   *
   * This is needed to hijack the default logging done by other libraries and
   * force them through log4j.
   */
  @JvmStatic
  fun initialize() {
    try {
      Configurator.initialize(
        YamlConfiguration(
          LogManager.getContext() as LoggerContext,
          ConfigurationSource(javaClass.getResourceAsStream("/log4j2.yml")!!)
        )
      )

      setNonRequestThreadVars("init0")
      LogManager.getLogger(javaClass).debug("Logger initialized")
    } catch (e: IOException) {
      throw RuntimeException(e)
    }
  }
}
