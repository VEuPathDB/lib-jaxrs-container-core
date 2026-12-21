package org.veupathdb.lib.container.jaxrs.config

import org.veupathdb.lib.container.jaxrs.utils.SecretString

interface DbOptions {
  /**
   * Returns an option of a lookup CN for determining DB connection details via LDAP
   */
  val lookupCn: String?

  /**
   * Returns an option of a host name for a database server.
   */
  val host: String?

  /**
   * Returns an option of a port number for a database server.
   */
  val port: Int?

  /**
   * Returns an option of a name of a database to connect to.
   */
  val name: String?

  /**
   * Returns an option of a database credentials username.
   */
  val user: String?

  /**
   * Returns an option of a database credentials password.
   */
  val pass: SecretString?

  /**
   * Returns an option of a database connection pool size value.
   */
  val poolSize: Int?

  val defaultFetchSize: Int?

  /**
   * Returns the display name for the database connection details.
   */
  val displayName: String
}

