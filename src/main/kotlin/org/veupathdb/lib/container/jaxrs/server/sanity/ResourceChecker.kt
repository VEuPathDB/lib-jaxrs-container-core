package org.veupathdb.lib.container.jaxrs.server.sanity

import org.veupathdb.lib.container.jaxrs.config.Options
import org.veupathdb.lib.container.jaxrs.server.ContainerResources
import org.veupathdb.lib.container.jaxrs.server.annotations.AdminRequired
import org.veupathdb.lib.container.jaxrs.server.annotations.Authenticated
import org.veupathdb.lib.container.jaxrs.server.middleware.AdminEndpointFilter
import org.veupathdb.lib.container.jaxrs.server.middleware.AuthFilter
import java.lang.reflect.AnnotatedElement

internal fun ContainerResources.sanityCheck(options: Options) {
  var usesAuth = false
  var usesAdmin = false

  (classes.asSequence() + instances.asSequence().map { it.javaClass } + singletons.asSequence().map { it.javaClass })
    .flatMap(::annotationTargets)
    .map(AnnotatedElement::getDeclaredAnnotations)
    .flatMap(Array<Annotation>::asSequence)
    .forEach {
      when (it) {
        is AdminRequired -> { usesAdmin = true }
        is Authenticated -> {
          usesAuth = true
          if (it.adminOverride != Authenticated.AdminOverrideOption.DISALLOW)
            usesAdmin = true
        }
      }
    }

  if (usesAuth)
    AuthFilter.validateOptions(options)
  if (usesAdmin)
    AdminEndpointFilter.validateOptions(options)
}

private fun annotationTargets(cls: Class<*>): Sequence<AnnotatedElement> = sequence {
  if (cls == Any::class.java)
    return@sequence

  yield(cls)

  for (method in cls.declaredMethods) {
    yield(method)
  }

  yieldAll(annotationTargets(cls.superclass))

  for (iface in cls.interfaces)
    yieldAll(annotationTargets(iface))
}