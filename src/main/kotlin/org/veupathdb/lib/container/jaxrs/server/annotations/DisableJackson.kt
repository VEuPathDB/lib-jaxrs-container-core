package org.veupathdb.lib.container.jaxrs.server.annotations

/**
 * Annotation that marks a resource method as not to be serialized by Jackson.
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER)
@Retention(AnnotationRetention.RUNTIME)
annotation class DisableJackson
