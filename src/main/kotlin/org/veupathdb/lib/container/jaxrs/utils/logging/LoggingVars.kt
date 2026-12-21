package org.veupathdb.lib.container.jaxrs.utils.logging

import org.slf4j.MDC
import kotlin.math.min

/**
 * Centralizes the assigning of log line vars (referenced in log4j2.yml patterns)
 */
object LoggingVars {
  private const val SHORTENED_ID_LENGTH = 5

  private const val SHORT_SESSION_ID = "sessionId"
  private const val SHORT_REQUEST_ID = "requestId"
  private const val REQUEST_START = "requestTimer"
  private const val TRACE_ID = "traceId"
  private const val IP_ADDRESS = "ipAddress"

  @JvmStatic
  fun setNonRequestThreadVars(threadId: String?) {
    setRequestThreadVars(threadId, threadId, "<no_ip_address>", threadId)
  }

  @JvmStatic
  fun setRequestThreadVars(
    requestId: String?,
    sessionId: String?,
    ipAddress: String?,
    traceId: String?
  ) {
    MDC.put(SHORT_REQUEST_ID, shorten(requestId))
    MDC.put(SHORT_SESSION_ID, shorten(sessionId))
    MDC.put(IP_ADDRESS, ipAddress)
    MDC.put(TRACE_ID, traceId)
    MDC.put(REQUEST_START, System.currentTimeMillis().toString())
  }

  private fun shorten(id: String?): String {
    return id?.substring(0, min(SHORTENED_ID_LENGTH, id.length)) ?: "empty"
  }

  @JvmStatic
  fun clear() {
    MDC.remove(SHORT_REQUEST_ID)
    MDC.remove(SHORT_SESSION_ID)
    MDC.remove(IP_ADDRESS)
    MDC.remove(TRACE_ID)
    MDC.remove(REQUEST_START)
  }
}
