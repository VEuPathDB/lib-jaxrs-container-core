package org.veupathdb.lib.container.jaxrs.server.middleware

import jakarta.annotation.Priority
import jakarta.ws.rs.*
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ResourceInfo
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.Provider
import org.gusdb.oauth2.client.OAuthClient
import org.gusdb.oauth2.exception.ExpiredTokenException
import org.gusdb.oauth2.exception.InvalidTokenException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.veupathdb.lib.container.jaxrs.Globals
import org.veupathdb.lib.container.jaxrs.config.Options
import org.veupathdb.lib.container.jaxrs.errors.InvalidConfigException
import org.veupathdb.lib.container.jaxrs.model.User
import org.veupathdb.lib.container.jaxrs.model.UserInfo
import org.veupathdb.lib.container.jaxrs.providers.OAuthProvider
import org.veupathdb.lib.container.jaxrs.providers.UserProvider
import org.veupathdb.lib.container.jaxrs.server.annotations.Authenticated
import org.veupathdb.lib.container.jaxrs.server.annotations.Authenticated.AdminOverrideOption
import org.veupathdb.lib.container.jaxrs.server.middleware.AdminEndpointFilter.Companion.requestHasValidAdminToken
import org.veupathdb.lib.container.jaxrs.utils.RequestKeys
import org.veupathdb.lib.container.jaxrs.utils.findResourceAnnotation
import org.veupathdb.lib.container.jaxrs.utils.findSubmittedParam
import java.util.concurrent.ConcurrentHashMap

/**
 * Provides client authentication checks for resource classes or methods
 * annotated with [Authenticated].
 *
 * Authentication is performed by extracting the components of the
 * `Auth-Key` request header and validating those components against
 * the user database.
 *
 * @see Authenticated
 */
@Provider
@Priority(4)
class AuthFilter(
  @param:Context
  private val resource: ResourceInfo,
): ContainerRequestFilter {
  private val logger: Logger = LoggerFactory.getLogger(javaClass)

  /**
   * Cache of resource references to AuthInfo details describing the auth
   * requirements and allowances of specific resources.
   */
  private val authRequirementsCache: MutableMap<String, AuthRequirements> =
    ConcurrentHashMap<String, AuthRequirements>(32)

  override fun filter(req: ContainerRequestContext) {
    // Determine what the auth requirements and/or allowances are for the target resource
    val requirements = fetchAuthRequirements()

    // look for admin and check valid (500/403), but only if needed
    val hasValidAdmin = requirements.adminDiscoveryRequired
    && requestHasValidAdminToken(req)

    // return now if no need to look up user information
    if (!requirements.userDiscoveryRequired)
      return

    // look for user submitted using normal auth (will abort with 401 if present but invalid, 500 if error)
    val authUser = findAuthUser(req)

    // check if admin override need not be considered
    if (!hasValidAdmin || requirements.overrideOption == AdminOverrideOption.DISALLOW) {
      // user required but not present
      if (authUser == null)
        throw err401Unauthorized()

      // non-guest user required but user is guest
      if (!requirements.guestsAllowed && authUser.isGuest)
        throw ForbiddenException()

      // set request_user user to submitted value
      req.setProperty(Globals.REQUEST_USER, authUser)

      return
    }

    // hasValidAdmin && override != disallow

    // find proxied user
    val proxiedUser = findProxiedUser(req)

    // if override is only allowed with proxied user but user not present, return 400
    if (requirements.overrideOption == AdminOverrideOption.ALLOW_WITH_USER && proxiedUser == null) {
      throw err400BadRequest()
    }

    // set proxied user as the "request user" (may be empty)
    proxiedUser?.also { req.setProperty(Globals.REQUEST_USER, it) }
  }

  private fun findAuthUser(req: ContainerRequestContext): User? {
    // user can choose to submit authorization value as header or query param
    val headerToken = req.headers.getFirst(RequestKeys.BEARER_TOKEN_HEADER)
      ?.let { OAuthClient.getTokenFromAuthHeader(it) }

    val paramToken = req.uriInfo.queryParameters
      .getFirst(RequestKeys.BEARER_TOKEN_QUERY_PARAM)

    val cookieToken = req.cookies[RequestKeys.BEARER_TOKEN_HEADER]?.value
    val bearerToken = resolveSingleValue(headerToken, paramToken, cookieToken)
      ?: return null

    // convert bearerToken to User

    val client = OAuthProvider.getOAuthClient()
    val oauthUrl = OAuthProvider.getOAuthUrl()

    try {
      // parse and validate the token and its signature
      val token = client.getValidatedEcdsaSignedToken(oauthUrl, bearerToken)

      // set token on the request in case application logic needs it
      req.setProperty(RequestKeys.BEARER_TOKEN_HEADER, token.tokenValue)

      // create new user from this token
      return User.UserImpl(client, oauthUrl, token)
    } catch (e: Exception) {
      if (e is InvalidTokenException || e is ExpiredTokenException) {
        logger.warn("User submitted invalid bearer token: {}", bearerToken)
        throw err401Unauthorized()
      }
      throw e
    }
  }

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃    Exception Type Constructors                     ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  private fun err400BadRequest(): WebApplicationException {
    return BadRequestException("Valid credentials must be submitted to this resource.")
  }

  private fun err401Unauthorized(): WebApplicationException {
    return NotAuthorizedException("Valid credentials must be submitted to this resource.")
  }

  private fun resolveSingleValue(
    headerValue: String?,
    paramValue: String?,
    cookieValue: String?,
  ): String? {
    // if both are submitted, they must match (no preference for one over the other)
    if (headerValue != null && paramValue != null && headerValue != paramValue) {
      logger.debug("Authentication failed: unequal auth header and query param values.")
      throw err400BadRequest()
    }

    // distill the three values to one (cookie last, only if other two are null)
    val submittedValue = headerValue ?: (paramValue ?: cookieValue)

    // treat blank values as missing
    return submittedValue?.takeUnless { it.isBlank() }
  }

  private fun findProxiedUser(req: ContainerRequestContext): UserInfo? {
    // find submitted value
    val proxiedIdOpt = req.findSubmittedParam(RequestKeys.PROXIED_USER_ID_HEADER)
      ?: return null

    val proxiedId: Long
    try {
      proxiedId = proxiedIdOpt.toLong()
    } catch (_: NumberFormatException) {
      logger.warn("Denied (401) attempt made to proxy guest user with invalid or non-numeric ID")
      throw err401Unauthorized()
    }

    // try to find registered user for this ID; guests can not be proxied
    val user = try {
      UserProvider.getUsersById(listOf(proxiedId))[proxiedId]
    } catch (e: Exception) {
      logger.error("failed during authentication: Failed to lookup user in account db", e)
      throw ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR, e)
    }

    if (user == null) {
      logger.warn("Denied (401) attempt made to proxy guest user with ID {}", proxiedId)
      throw err401Unauthorized()
    }

    return user
  }

  private fun fetchAuthRequirements(): AuthRequirements {
    val ref = resource.resourceClass.getCanonicalName() + "#" + resource.resourceMethod.name
    return authRequirementsCache.computeIfAbsent(ref) { AuthRequirements(resource) }
  }

  private class AuthRequirements(resource: ResourceInfo) {
    // flags indicating whether to probe submitted values
    val adminDiscoveryRequired: Boolean
    val userDiscoveryRequired: Boolean

    // flags indicating how to handle submitted values
    val guestsAllowed: Boolean
    val overrideOption: AdminOverrideOption

    init {
      val authAnnotationOpt = resource.findResourceAnnotation<Authenticated>()

      userDiscoveryRequired = authAnnotationOpt != null

      overrideOption = authAnnotationOpt?.adminOverride
        ?: AdminOverrideOption.DISALLOW

      adminDiscoveryRequired = overrideOption != AdminOverrideOption.DISALLOW

      guestsAllowed = userDiscoveryRequired && authAnnotationOpt.allowGuests
    }
  }

  companion object {
    @JvmStatic
    fun validateOptions(options: Options) {
      if (anyIsEmpty(options.oauthUrl, options.oauthClientId, options.oauthClientSecret?.value))
        throw InvalidConfigException("missing required OAuth configuration values")
    }

    private fun anyIsEmpty(vararg opts: String?): Boolean {
      for (opt in opts) {
        if (opt.isNullOrBlank())
          return true
      }

      return false
    }
  }
}
