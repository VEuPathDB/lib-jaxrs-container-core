package org.veupathdb.lib.container.jaxrs.utils.db

import org.veupathdb.lib.container.jaxrs.utils.SecretString

data class ConnectionDetails(
  /**
   * Returns the host address for the connection.
   */
  val host: String,

  /**
   * Returns the host port for the connection.
   */
  val port: Int,

  /**
   * Returns the connection credentials username.
   */
  val user: String,

  /**
   * Returns the connection credentials password.
   */
  val password: SecretString,

  /**
   * Returns the name of the database.
   */
  val dbName: String,

  /**
   * Returns the connection pool size for this connection.
   */
  val poolSize: Int,

  val fetchSize: Int,
)
