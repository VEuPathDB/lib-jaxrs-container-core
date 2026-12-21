package org.veupathdb.lib.container.jaxrs.server.middleware

import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter
import jakarta.ws.rs.ext.Provider
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Provides a mechanism for services classes that implement generated service
 * interfaces (via RAML) to set response headers.  To do so, the service should
 * get an injected ContainerRequestContext and add a property with name equal
 * to this class's CUSTOM_HEADERS_KEY constant.  The value should be a
 * Map&lt;String,String&gt; containing desired header name/value entries.
 */
@Provider
class CustomResponseHeadersFilter: ContainerResponseFilter {
  override fun filter(req: ContainerRequestContext, res: ContainerResponseContext) {
    val o = req.getProperty(CUSTOM_HEADERS_KEY) ?: return

    if (o is MutableMap<*, *>) {
      for ((key, value) in o) {
        if (key !is String) {
          throw makeTypeException("entry key", key, String::class.java)
        }

        if (value !is String) {
          throw makeTypeException("entry value", value, String::class.java)
        }

        res.headers.add(key, value)
      }
    } else {
      throw makeTypeException("map", o, MutableMap::class.java)
    }
  }

  private fun makeTypeException(name: String, obj: Any?, requiredClass: Class<*>): RuntimeException {
    val e = RuntimeException(
      "Invalid type sent for '${CUSTOM_HEADERS_KEY}' " + name +
      "; must be " + requiredClass.getName() + ", but was " + (if (obj == null) "null" else obj.javaClass.getName())
    )
    LOG.error("Bad property sent to " + CustomResponseHeadersFilter::class.java.getSimpleName(), e)
    return e
  }

  companion object {
    private val LOG: Logger = LoggerFactory.getLogger(CustomResponseHeadersFilter::class.java)

    /**
     * Attribute service classes should fill on the ContainerRequestContext
     * to set custom headers on the response.
     */
    const val CUSTOM_HEADERS_KEY: String = "CUSTOM_HEADERS"
  }
}
