package org.veupathdb.lib.container.jaxrs.providers

import jakarta.ws.rs.core.HttpHeaders
import org.glassfish.jersey.server.ContainerRequest
import org.gusdb.oauth2.client.veupathdb.OAuthQuerier
import org.veupathdb.lib.container.jaxrs.Globals
import org.veupathdb.lib.container.jaxrs.model.UserInfo
import org.veupathdb.lib.container.jaxrs.providers.OAuthProvider.getOAuthClient
import org.veupathdb.lib.container.jaxrs.providers.OAuthProvider.getOAuthConfig

object UserProvider {
  @JvmStatic
  fun lookupUser(req: ContainerRequest): UserInfo? =
    findRequestProp(req, UserInfo::class.java, Globals.REQUEST_USER)

  @JvmStatic
  fun getSubmittedAuth(req: ContainerRequest): Pair<String, String>? =
    // look for bearer token on request first
    findRequestProp(req, String::class.java, HttpHeaders.AUTHORIZATION) // convert to submittable pair
      ?.let { token -> HttpHeaders.AUTHORIZATION to "Bearer $token" }
      // Allow for services that don't use auth themselves to fetch auth headers
      // to forward with requests made by the consuming service to other services
      // which may perform auth checks themselves.
      //
      // FIXME: this only checks for an auth header, but auth may also be
      //        provided via other means!
      ?: req.requestHeaders.getFirst(HttpHeaders.AUTHORIZATION)
        ?.let { token -> HttpHeaders.AUTHORIZATION to token }

  @JvmStatic
  fun getUsersById(userIds: Collection<Long>): Map<Long, UserInfo> =
    OAuthQuerier.getUsersById(getOAuthClient(), getOAuthConfig(), userIds, UserInfo::UserInfoImpl)

  @JvmStatic
  fun getUsersByEmail(emails: Collection<String>): Map<String, UserInfo> =
    OAuthQuerier.getUsersByEmail(getOAuthClient(), getOAuthConfig(), emails, UserInfo::UserInfoImpl)

  private fun <T> findRequestProp(req: ContainerRequest, clazz: Class<T>, key: String): T? =
    req.getProperty(key)?.let(clazz::cast)
}
