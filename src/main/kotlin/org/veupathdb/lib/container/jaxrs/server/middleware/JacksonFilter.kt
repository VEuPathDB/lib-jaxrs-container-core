package org.veupathdb.lib.container.jaxrs.server.middleware

import com.fasterxml.jackson.core.JsonParseException
import com.fasterxml.jackson.databind.JsonMappingException
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.type.CollectionType
import jakarta.annotation.Priority
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.container.ResourceInfo
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.MultivaluedMap
import jakarta.ws.rs.ext.MessageBodyReader
import jakarta.ws.rs.ext.MessageBodyWriter
import jakarta.ws.rs.ext.Provider
import org.veupathdb.lib.container.jaxrs.server.ext.UnprocessableEntityException
import org.veupathdb.lib.container.jaxrs.server.annotations.DisableJackson
import org.veupathdb.lib.container.jaxrs.view.error.BasicError
import org.veupathdb.lib.jackson.json.Json
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

/**
 * Jackson JSON (De)Serialization Filter
 *
 * Serializes non-text response bodies to JSON.  Deserializes JSON request
 * bodies into the handler method's declared input type.
 *
 * This filter will only kick in if the following conditions are met:
 *
 *  For requests and responses: the `Content-Type` header matches the pattern
 *  `^.+/json$`.
 *
 *  For responses: the handler method return type is not one of:
 *  * [String]
 *  * [CharSequence]
 */
@Provider
@Priority(5)
class JacksonFilter: MessageBodyReader<Any?>, MessageBodyWriter<Any?> {
  @Context
  private val res: ResourceInfo? = null

  override fun isReadable(
    type: Class<*>?,
    genericType: Type?,
    annotations: Array<Annotation>?,
    mediaType: MediaType
  ): Boolean {
    return SUBTYPE == mediaType.subtype
  }

  override fun isWriteable(
    type: Class<*>,
    genericType: Type?,
    annotations: Array<Annotation>,
    mediaType: MediaType
  ): Boolean {
    // If it's an error type, kick in always
    if (BasicError::class.java.isAssignableFrom(type))
      return true

    if (Exception::class.java.isAssignableFrom(type))
      return true

    // bail if it's not a json target
    if (SUBTYPE != mediaType.subtype)
      return false

    return annotations.none { it is DisableJackson }
  }

  @Throws(IOException::class, WebApplicationException::class)
  override fun writeTo(
    o: Any?,
    type: Class<*>?,
    genericType: Type?,
    annotations: Array<Annotation?>?,
    mediaType: MediaType?,
    httpHeaders: MultivaluedMap<String?, Any?>?,
    entityStream: OutputStream?
  ) {
    JacksonInstance.writeValue(entityStream, o)
  }

  @Throws(IOException::class, WebApplicationException::class)
  override fun readFrom(
    type: Class<Any?>,
    genericType: Type,
    annotations: Array<Annotation>?,
    mediaType: MediaType?,
    httpHeaders: MultivaluedMap<String?, String?>?,
    entityStream: InputStream?
  ): Any? {
    try {
      if (Collection::class.java.isAssignableFrom(type)) {
        val pType = genericType as ParameterizedType

        @Suppress("UNCHECKED_CAST")
        val typeFac: CollectionType? = JacksonInstance.typeFactory
          .constructCollectionType(
            type as Class<out Collection<*>>,
            pType.actualTypeArguments[0] as Class<*>
          )

        return JacksonInstance.readValue(entityStream, typeFac)
      }

      return JacksonInstance.readValue(entityStream, type)
    } catch (e: JsonParseException) {
      throw BadRequestException(e.message)
    } catch (e: JsonMappingException) {
      val message = e.message!!
        .split(" at".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[0]
        .replace(" \\(class [^)]+\\)".toRegex(), "")

      if (e.getPath() != null && e.getPath().isEmpty())
        throw UnprocessableEntityException(listOf(message))

      throw UnprocessableEntityException(mapOf(e.getPath()[0].fieldName to listOf(message)))
    }
  }

  companion object {
    private const val SUBTYPE = "json"

    var JacksonInstance: ObjectMapper = Json.Mapper
  }
}
