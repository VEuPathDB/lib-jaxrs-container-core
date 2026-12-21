package org.veupathdb.lib.container.jaxrs.model

import org.gusdb.oauth2.client.OAuthClient
import org.gusdb.oauth2.client.ValidatedToken

/**
 * Interface for container core users serves two purposes:
 * 1. Allows services using this library to not directly depend on oauth2 client code
 * 2. Allows future container-core-specific fields to be added
 */
interface User: org.gusdb.oauth2.client.veupathdb.User, UserInfo {
  val authenticationTokenValue: String?
    // provides ability to access raw token value without directly depending on OAuth library
    get() = authenticationToken.tokenValue

  class UserImpl(
    client: OAuthClient,
    oauthUrl: String,
    token: ValidatedToken
  ): org.gusdb.oauth2.client.veupathdb.UserImpl(client, oauthUrl, token), User
}
