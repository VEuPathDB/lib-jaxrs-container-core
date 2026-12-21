package org.veupathdb.lib.container.jaxrs.server

import jakarta.ws.rs.ApplicationPath
import org.glassfish.jersey.server.ResourceConfig
import org.veupathdb.lib.container.jaxrs.config.Options
import org.veupathdb.lib.container.jaxrs.health.OAuthServiceDependency
import org.veupathdb.lib.container.jaxrs.providers.DependencyProvider
import org.veupathdb.lib.container.jaxrs.server.controller.ApiDocService
import org.veupathdb.lib.container.jaxrs.server.controller.HealthController
import org.veupathdb.lib.container.jaxrs.server.controller.MetricsService
import org.veupathdb.lib.container.jaxrs.server.middleware.*
import org.veupathdb.lib.jaxrs.raml.multipart.MultipartApplicationEventListener
import org.veupathdb.lib.jaxrs.raml.multipart.MultipartMessageBodyReader

/**
 * Container Meta Resources
 *
 *
 * Universal services that should be available in all containerized services.
 *
 *
 * This class is intended for framework internal use and is subject to change
 * with framework updates.
 */
@ApplicationPath("/")
abstract class ContainerResources(private val opts: Options): ResourceConfig() {
  init {
    registerClasses(*DEFAULT_CLASSES)

    if (opts.corsEnabled)
      enableCors()

    for (o in resources()) {
      if (o is Class<*>)
        register(o)
      else
        register(o)
    }
  }

  /**
   * Enable cross-origin request allowance headers.
   */
  fun enableCors() {
    register(CorsFilter::class.java)
  }

  /**
   * Enable OAuth authentication checks for annotated resources.
   *
   *
   * Enabling this feature requires that the OAuth config options are set.  If
   * those options are not provided the service will fail to start up.
   */
  @Suppress("unused")
  fun enableAuth() {
    register(AuthFilter::class.java)
    DependencyProvider.register(OAuthServiceDependency(opts.oauthUrl!!, 443))
  }

  /**
   * Enable Jersey trace response headers.
   */
  @Suppress("unused")
  fun enableJerseyTrace() {
    property("jersey.config.server.tracing.type", "ALL")
    property("jersey.config.server.tracing.threshold", "VERBOSE")
  }

  /**
   * Returns an array of JaxRS endpoints, providers, and contexts.
   *
   *
   * Entries in the array can be either classes or instances.
   */
  protected abstract fun resources(): Array<Any>

  companion object {
    private val DEFAULT_CLASSES = arrayOf(
      MultipartApplicationEventListener::class.java,
      MultipartMessageBodyReader::class.java,

      JacksonFilter::class.java,
      PrometheusFilter::class.java,
      RequestIdFilter::class.java,
      CustomResponseHeadersFilter::class.java,
      AdminEndpointFilter::class.java,

      ApiDocService::class.java,
      HealthController::class.java,
      MetricsService::class.java,
      ErrorMapper::class.java
    )
  }
}
