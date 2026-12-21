@file:JvmName("AnnotationUtil")

package org.veupathdb.lib.container.jaxrs.utils

import jakarta.ws.rs.container.ResourceInfo
import java.lang.reflect.AnnotatedElement
import java.util.Optional
import kotlin.jvm.java
import kotlin.reflect.KClass

fun <T: Annotation> findResourceAnnotation(resource: ResourceInfo, annotationClass: Class<T>): Optional<T> =
  // allow method to override class annotation, so look on method first
  Optional.ofNullable(findAnnotation(resource.resourceMethod, annotationClass)
    ?: findAnnotation(resource.resourceClass, annotationClass))

@JvmSynthetic
fun <T: Annotation> findResourceAnnotation(resource: ResourceInfo, annotationClass: KClass<T>) =
  findAnnotation(resource.resourceMethod, annotationClass.java)
    ?: findAnnotation(resource.resourceClass, annotationClass.java)

private fun <T: Annotation> findAnnotation(element: AnnotatedElement, annotationClass: Class<T>) =
  element.declaredAnnotations
    .asSequence()
    .filterIsInstance(annotationClass)
    .firstOrNull()

inline fun <reified T: Annotation> ResourceInfo.findResourceAnnotation() =
  findResourceAnnotation(this, T::class)
