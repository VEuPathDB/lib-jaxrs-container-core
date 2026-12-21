package org.veupathdb.lib.container.jaxrs.server.middleware

import jakarta.ws.rs.NotAuthorizedException
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ResourceInfo
import jakarta.ws.rs.core.Context
import org.veupathdb.lib.container.jaxrs.errors.InvalidConfigException
import org.veupathdb.lib.container.jaxrs.config.Options
import org.veupathdb.lib.container.jaxrs.providers.OptionsProvider
import org.veupathdb.lib.container.jaxrs.server.annotations.AdminRequired
import org.veupathdb.lib.container.jaxrs.utils.findResourceAnnotation
import org.veupathdb.lib.container.jaxrs.utils.findSubmittedParam
import org.veupathdb.lib.container.jaxrs.utils.RequestKeys

class AdminEndpointFilter(
  @param:Context
  private val resource: ResourceInfo,
): ContainerRequestFilter {
  override fun filter(requestContext: ContainerRequestContext) {
    // Skip requests whose resource isn't annotated with @AdminRequired
    resource.findResourceAnnotation<AdminRequired>() ?: return

    if (!requestContext.hasValidAdminToken())
      throw NotAuthorizedException("unauthorized")
  }

  companion object {
    private val adminToken: String
      get() = OptionsProvider.options
        .adminAuthToken!!
        .value

    @JvmStatic
    fun validateOptions(options: Options) {
      options.adminAuthToken
        ?: throw InvalidConfigException("AdminEndpointFilter was enabled but no admin auth token value was configured")
    }

    @JvmSynthetic
    fun ContainerRequestContext.hasValidAdminToken() =
      requestHasValidAdminToken(this)

    @JvmStatic
    fun requestHasValidAdminToken(req: ContainerRequestContext): Boolean =
      req.findSubmittedParam(RequestKeys.ADMIN_TOKEN_HEADER) == adminToken
  }
}