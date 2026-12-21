package org.veupathdb.lib.container.jaxrs.server.annotations

/**
 * Annotation that flags a resource as requiring valid user authentication to
 * execute.
 */
@Target(
  AnnotationTarget.FUNCTION,
  AnnotationTarget.PROPERTY_GETTER,
  AnnotationTarget.PROPERTY_SETTER,
  AnnotationTarget.CLASS
)
@Retention(AnnotationRetention.RUNTIME)
annotation class Authenticated
  (
  /**
   * Whether to allow guest users to access this resource.  Defaults to `false`.
   *
   * @return whether guest users are allowed to access this resource
   */
  val allowGuests: Boolean = false,

  /**
   * Applies an override option to this resource.
   *
   * Defaults to [AdminOverrideOption.DISALLOW].
   *
   * @return which [AdminOverrideOption] applies to this resource
   */
  val adminOverride: AdminOverrideOption = AdminOverrideOption.DISALLOW
) {
  enum class AdminOverrideOption {
    /** (default if missing) admin is irrelevant  */
    DISALLOW,

    /**
     * allow access only if admin token is present and valid and proxied-user-id
     * header/query-param is present
     */
    ALLOW_WITH_USER,

    /**
     * allow access only if admin token is present; proxied user discovery will
     * be attempted via proxied-user-id header/query-param but resource will be
     * visited with an empty user if missing
     */
    ALLOW_ALWAYS
  }
}
