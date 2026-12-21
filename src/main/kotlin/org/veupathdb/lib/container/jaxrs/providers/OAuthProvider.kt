package org.veupathdb.lib.container.jaxrs.providers

import org.gusdb.oauth2.client.KeyStoreTrustManager
import org.gusdb.oauth2.client.OAuthClient
import org.gusdb.oauth2.client.OAuthConfig
import org.veupathdb.lib.container.jaxrs.errors.InvalidConfigException
import java.nio.file.Paths

object OAuthProvider {
  @JvmStatic
  fun getOAuthUrl(): String =
    OptionsProvider.options.oauthUrl
      ?: throw InvalidConfigException("OAuth URL is required for this service")

  @JvmStatic
  fun getOAuthClient(): OAuthClient {
    // if key store config is passed (probably mount of /etc/pki/java/cacerts), use it and optional pass phrase
    // otherwise use trust manager that trusts everyone
    val tm = with(OptionsProvider.options) {
      keyStoreFile
        ?.let { KeyStoreTrustManager(Paths.get(it), keyStorePassPhrase?.value ?: "") }
        ?: KeyStoreTrustManager()
    }

    return OAuthClient(tm)
  }

  @JvmStatic
  fun getOAuthConfig(): OAuthConfig =
    OAuthConfig.build(
      getOAuthUrl(),
      OptionsProvider.options.oauthClientId
        ?: throw InvalidConfigException("Client ID is required for this service"),
      OptionsProvider.options.oauthClientSecret?.value
        ?: throw InvalidConfigException("Client secret is required for this service"),
    )
}
