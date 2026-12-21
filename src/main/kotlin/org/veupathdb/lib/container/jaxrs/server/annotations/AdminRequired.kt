package org.veupathdb.lib.container.jaxrs.server.annotations

/**
 * Annotation that flags a resource as requiring an admin token value before
 * processing.  When used, a resource method will not run, and a 403 Forbidden
 * response will be returned.
 */
@Target(
  AnnotationTarget.FUNCTION,
  AnnotationTarget.PROPERTY_GETTER,
  AnnotationTarget.PROPERTY_SETTER,
  AnnotationTarget.CLASS
)
@Retention(AnnotationRetention.RUNTIME)
annotation class AdminRequired
