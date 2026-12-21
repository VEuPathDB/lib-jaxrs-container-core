package org.veupathdb.lib.container.jaxrs.utils.logging

import org.apache.logging.log4j.core.LogEvent
import org.apache.logging.log4j.core.config.plugins.Plugin
import org.apache.logging.log4j.core.pattern.ConverterKeys
import org.apache.logging.log4j.core.pattern.LogEventPatternConverter
import org.apache.logging.log4j.core.pattern.PatternConverter
import org.apache.logging.log4j.util.PerformanceSensitive
import org.apache.logging.log4j.util.ReadOnlyStringMap
import org.apache.logging.log4j.util.StringBuilders
import org.apache.logging.log4j.util.TriConsumer

/*
* Licensed to the Apache Software Foundation (ASF) under one or more
* contributor license agreements. See the NOTICE file distributed with
* this work for additional information regarding copyright ownership.
* The ASF licenses this file to You under the Apache license, Version 2.0
* (the "License"); you may not use this file except in compliance with
* the License. You may obtain a copy of the License at
*
*      http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the license for the specific language governing permissions and
* limitations under the license.
*/

/**
 * This class is identical to Log4J 2.x's MdcPatternConverter EXCEPT for a
 * change to the format() method where we convert the request start time into
 * a request duration at the time this line is being logged.  Unfortunately,
 * it is a lot less efficient than the hack we used in Log4j 1.x since we need
 * to parse the stored String value back into a Long for comparison to the
 * current time.  But the feature is handy enough to warrant this cost.
 *
 * @author rdoherty
 *
 * @param options options, may be null.
 */
@Plugin(name = "RequestDurationPatternConverter", category = PatternConverter.CATEGORY)
@ConverterKeys("cmdc")
@PerformanceSensitive("allocation")
class RequestDurationPatternConverter private constructor(options: Array<String>?): LogEventPatternConverter(
  if (!options.isNullOrEmpty()) "MDC{" + options[0] + '}' else "MDC",
  "mdc",
) {
  /**
   * Name of property to output.
   */
  private val key: String?
  private val keys: Array<String?>?
  private val full: Boolean

  init {
    if (!options.isNullOrEmpty()) {
      full = false
      if (options[0].indexOf(',') > 0) {
        keys = options[0].split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        for (i in keys.indices) {
          keys[i] = keys[i]!!.trim { it <= ' ' }
        }
        key = null
      } else {
        keys = null
        key = options[0]
      }
    } else {
      full = true
      key = null
      keys = null
    }
  }

  override fun format(event: LogEvent, toAppendTo: StringBuilder) {
    val contextData = event.contextData

    // if there is no additional options, we output every single
    // Key/Value pair for the MDC in a similar format to Hashtable.toString()
    if (full) {
      if (contextData == null || contextData.isEmpty) {
        toAppendTo.append("{}")
        return
      }
      appendFully(contextData, toAppendTo)
    } else {
      if (keys != null) {
        if (contextData == null || contextData.isEmpty) {
          toAppendTo.append("{}")
          return
        }
        appendSelectedKeys(keys, contextData, toAppendTo)
      } else if (contextData != null) {
        // otherwise they just want a single key output
        val value = contextData.getValue<Any?>(key)
        if (value != null) {
          //#####################################################################
          // NOTE!!!  This is the only change to log4j2's MdcPatternConverter!
          //#####################################################################
          StringBuilders.appendValue(toAppendTo, getRequestDuration(value))
        }
      }
    }
  }

  companion object {
    /**
     * Obtains an instance of PropertiesPatternConverter.
     *
     * @param options options, may be null or first element contains name of property to format.
     * @return instance of PropertiesPatternConverter.
     */
    @JvmStatic
    fun newInstance(options: Array<String>?): RequestDurationPatternConverter {
      return RequestDurationPatternConverter(options)
    }

    private val WRITE_KEY_VALUES_INTO: TriConsumer<String, Any?, StringBuilder> =
      TriConsumer<String, Any?, StringBuilder> { key, value, sb ->
        sb.append(key).append('=')
        StringBuilders.appendValue(sb, value)
        sb.append(", ")
      }

    /**
     * Converts the object passed to a String first, then tries to convert to a
     * Long for comparison against the current system time (millisecs) in order
     * to calculate the duration from a start time to now.  After subtraction,
     * converts back to a String and appends "ms" before returning.
     *
     * @param requestStartTime (String) object stored in MDC as a start time (should be convertable to Long)
     * @return the duration between the start time and "now" in milliseconds (with "ms" suffix)
     */
    fun getRequestDuration(requestStartTime: Any?): String {
      if (requestStartTime == null) {
        return "N/A"
      }
      return try {
        (System.currentTimeMillis() - requestStartTime.toString().toLong()).toString() + "ms"
      } catch (_: NumberFormatException) {
        "N/A"
      }
    }

    private fun appendFully(contextData: ReadOnlyStringMap, toAppendTo: StringBuilder) {
      toAppendTo.append("{")
      val start = toAppendTo.length
      contextData.forEach(WRITE_KEY_VALUES_INTO, toAppendTo)
      val end = toAppendTo.length
      if (end > start) {
        toAppendTo.setCharAt(end - 2, '}')
        toAppendTo.deleteCharAt(end - 1)
      } else {
        toAppendTo.append('}')
      }
    }

    private fun appendSelectedKeys(keys: Array<String?>, contextData: ReadOnlyStringMap, sb: StringBuilder) {
      // Print all the keys in the array that have a value.
      val start = sb.length
      sb.append('{')
      for (i in keys.indices) {
        val theKey: String = keys[i]!!
        val value = contextData.getValue<Any?>(theKey)
        if (value != null) { // !contextData.containskey(theKey)
          if (sb.length - start > 1) {
            sb.append(", ")
          }
          sb.append(theKey).append('=')
          StringBuilders.appendValue(sb, value)
        }
      }
      sb.append('}')
    }
  }
}
