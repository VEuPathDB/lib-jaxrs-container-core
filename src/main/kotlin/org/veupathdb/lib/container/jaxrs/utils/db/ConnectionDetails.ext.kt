@file:JvmName("ConnectionDetailsUtil")
package org.veupathdb.lib.container.jaxrs.utils.db

import org.gusdb.fgputil.db.platform.SupportedPlatform
import org.gusdb.fgputil.db.pool.ConnectionPoolConfig
import org.gusdb.fgputil.db.pool.SimpleDbConfig
import org.slf4j.LoggerFactory
import org.veupathdb.lib.container.jaxrs.config.DbOptions
import org.veupathdb.lib.container.jaxrs.utils.ldap.LDAPOptions
import org.veupathdb.lib.ldap.LDAP
import org.veupathdb.lib.ldap.LDAPConfig
import org.veupathdb.lib.ldap.LDAPHost

@Suppress("unused")
@JvmName("newConnectionDetails")
fun ConnectionDetails(opts: DbOptions): ConnectionDetails {
  val log = LoggerFactory.getLogger(ConnectionDetails::class.java)

  log.debug("Setting up connection for db {}", opts.displayName)

  val user = opts.user ?: missingPropErr(opts)
  val pass = opts.pass ?: missingPropErr(opts)
  val poolSize = opts.poolSize ?: DbManager.DEFAULT_POOL_SIZE
  val fetchSize = opts.defaultFetchSize ?: DbManager.DEFAULT_FETCH_SIZE


  if (opts.lookupCn != null) {
    val hosts = (LDAPOptions.hosts ?: missingLdapInfo(opts, "hosts"))
      .map(LDAPHost::ofString)

    val baseDn = LDAPOptions.baseDn ?: missingLdapInfo(opts, "baseDn")

    val connectionInfo = LDAP(LDAPConfig(hosts, baseDn))
      .requireSingularNetDesc(opts.lookupCn!!)

    return ConnectionDetails(
      host = connectionInfo.host,
      port = connectionInfo.port,
      user = user,
      password = pass,
      dbName = connectionInfo.identifier,
      poolSize = poolSize,
      fetchSize = fetchSize,
    )
  }

  val host = opts.host ?: missingPropErr(opts)
  val port = opts.port ?: missingPropErr(opts)
  val name = opts.name ?: missingPropErr(opts)

  return ConnectionDetails(
    host = host,
    port = port,
    user = user,
    password = pass,
    dbName = name,
    poolSize = poolSize,
    fetchSize = fetchSize,
  )
}

@Suppress("unused")
fun ConnectionDetails.makeJdbcString(): String =
  SupportedPlatform.POSTGRESQL.platformInstance.getConnectionUrl(host, port, dbName)

@Suppress("unused")
fun ConnectionDetails.toFgpUtilConfig(): ConnectionPoolConfig =
  SimpleDbConfig.create(
    SupportedPlatform.POSTGRESQL,
    makeJdbcString(),
    user,
    password.value,
    poolSize,
    fetchSize
  )

private fun missingLdapInfo(opts: DbOptions, field: String): Nothing =
  throw RuntimeException(
    opts.displayName + " was configured with lookupCn but LDAP " + field + " value was not configured."
  )

private const val ERR_MISSING_ARGS = ($$"Invalid DB connection config for %1$s.\n\n"
  + "See the project readme for information about how to configure/run this"
  + " service.")

private fun missingPropErr(opts: DbOptions): Nothing =
  throw RuntimeException(String.format(ERR_MISSING_ARGS, opts.displayName))
