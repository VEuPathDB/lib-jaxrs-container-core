package org.veupathdb.lib.container.jaxrs.config

import org.veupathdb.lib.container.jaxrs.utils.SecretString
import java.lang.reflect.Field

class EnvOptionsLoader {
  private val keyConverters = HashMap<String, (String) -> Any?>()
  private val typeConverters = HashMap<Class<*>, (String) -> Any?>()

  init {
    makeDefaultConverters()
  }

  fun setConverter(key: String, fn: (String) -> Any?) {
    keyConverters[key] = fn
  }

  fun <T> setConverter(type: Class<T>, fn: (String) -> T) {
    typeConverters[type] = fn
  }

  @JvmOverloads
  fun loadOptions(options: Options, env: Map<String, String?> = System.getenv()) {
    findEnvVars(options.javaClass)
      .filter { [key] -> !env[key].isNullOrBlank() }
      .onEach { [_, field] -> field.isAccessible = true }
      .forEach { [key, field] ->
        if (key in keyConverters)
          field.set(options, keyConverters[key]!!.invoke(env[key]!!))
        else
          options.trySetValue(field, env[key]!!)
      }
  }

  private fun findEnvVars(cls: Class<out Options>): Sequence<Pair<String, Field>> {
    var out = emptySequence<Pair<String, Field>>()

    if (cls != Options::class.java) {
      out = findEnvVars(cls.superclass as Class<out Options>)
    }

    return out + cls.declaredFields.asSequence()
      .mapNotNull(::getAnnotatedField)
      .flatMap { [ann, field] ->
        if (ann.aliases.isNotEmpty())
          ann.aliases.asSequence().map { it to field } + sequenceOf(ann.name to field)
        else
          sequenceOf(ann.name to field)
      }
  }

  private fun Any.trySetValue(field: Field, value: String) {
    field.set(this, typeConverters[field.type]?.invoke(value))
  }

  private fun makeDefaultConverters() {
    setConverter(Byte::class.java, String::toByte)
    setConverter(Byte::class.javaPrimitiveType!!, String::toByte)
    setConverter(Short::class.java, String::toShort)
    setConverter(Short::class.javaPrimitiveType!!, String::toShort)
    setConverter(Int::class.java, String::toInt)
    setConverter(Int::class.javaPrimitiveType!!, String::toInt)
    setConverter(Long::class.java, String::toLong)
    setConverter(Long::class.javaPrimitiveType!!, String::toLong)

    setConverter(Float::class.java, String::toFloat)
    setConverter(Float::class.javaPrimitiveType!!, String::toFloat)
    setConverter(Double::class.java, String::toDouble)
    setConverter(Double::class.javaPrimitiveType!!, String::toDouble)

    setConverter(Boolean::class.java, String::toBoolean)
    setConverter(Boolean::class.javaPrimitiveType!!, String::toBoolean)

    setConverter(String::class.java) { it }
    setConverter(SecretString::class.java, ::SecretString)
  }

  private fun getAnnotatedField(field: Field): Pair<EnvVar, Field>? =
    field.getDeclaredAnnotation(EnvVar::class.java)?.let { it to field }
}