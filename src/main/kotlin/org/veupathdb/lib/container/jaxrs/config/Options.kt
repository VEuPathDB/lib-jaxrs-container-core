package org.veupathdb.lib.container.jaxrs.config

import org.veupathdb.lib.container.jaxrs.utils.SecretString

/**
 * CLI Options.
 */
open class Options {
  // region Server Options

  @EnvVar("SERVER_PORT")
  var serverPort: Int? = null

  @EnvVar("ENABLE_CORS")
  var corsEnabled: Boolean = false

  @EnvVar("ADMIN_AUTH_TOKEN")
  var adminAuthToken: SecretString? = null

  // endregion Server Options

  // region External Resource Options

  // region LDAP

  @EnvVar("LDAP_SERVERS", ["LDAP_SERVER"])
  var ldapServers: String? = null

  @EnvVar("DB_LOOKUP_BASE_DN")
  var dbLookupBaseDn: String? = null

  // endregion LDAP

  // region OAuth Config

  @EnvVar("OAUTH_URL")
  var oauthUrl: String? = null

  @EnvVar("OAUTH_CLIENT_ID")
  var oauthClientId: String? = null

  @EnvVar("OAUTH_CLIENT_SECRET")
  var oauthClientSecret: SecretString? = null

  @EnvVar("KEY_STORE_FILE")
  var keyStoreFile: String? = null

  @EnvVar("KEY_STORE_PASS_PHRASE")
  var keyStorePassPhrase: SecretString? = null

  // endregion OAuth Config

  // region App DB

  @EnvVar("APP_DB_LOOKUP_CN")
  var appDbLookupCn: String? = null

  @EnvVar("APP_DB_HOST")
  var appDbHost: String? = null

  @EnvVar("APP_DB_PORT")
  var appDbPort: Int? = null

  @EnvVar("APP_DB_USER")
  var appDbUser: String? = null

  @EnvVar("APP_DB_NAME")
  var appDbName: String? = null

  @EnvVar("APP_DB_PASS")
  var appDbPass: SecretString? = null

  @EnvVar("APP_DB_POOL_SIZE")
  var appDbPoolSize: Int = 5

  @EnvVar("APP_DB_FETCH_SIZE")
  var appDbFetchSize: Int? = null

  // endregion App DB

  // region Account DB

  @EnvVar("ACCT_DB_LOOKUP_CN")
  var acctDbLookupCn: String? = null

  @EnvVar("ACCT_DB_HOST")
  var acctDbHost: String? = null

  @EnvVar("ACCT_DB_PORT")
  var acctDbPort: Int? = null

  @EnvVar("ACCT_DB_USER")
  var acctDbUser: String? = null

  @EnvVar("ACCT_DB_NAME")
  var acctDbName: String? = null

  @EnvVar("ACCT_DB_PASS")
  var acctDbPass: SecretString? = null

  @EnvVar("ACCT_DB_POOL_SIZE")
  var acctDbPoolSize: Int = 5

  @EnvVar("ACCT_DB_FETCH_SIZE")
  var acctDbFetchSize: Int? = null

  // endregion Account DB

  // region User DB

  @EnvVar("USER_DB_LOOKUP_CN")
  var userDbLookupCn: String? = null

  @EnvVar("USER_DB_HOST")
  var userDbHost: String? = null

  @EnvVar("USER_DB_PORT")
  var userDbPort: Int? = null

  @EnvVar("USER_DB_USER")
  var userDbUser: String? = null

  @EnvVar("USER_DB_NAME")
  var userDbName: String? = null

  @EnvVar("USER_DB_PASS")
  var userDbPass: SecretString? = null

  @EnvVar("USER_DB_POOL_SIZE")
  var userDbPoolSize: Int = 5

  @EnvVar("USER_DB_SCHEMA")
  var userDbSchema: String? = null

  @EnvVar("USER_DB_FETCH_SIZE")
  var userDbFetchSize: Int? = null

  // endregion User DB

  // endregion External Resources
}
