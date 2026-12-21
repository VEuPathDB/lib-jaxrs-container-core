package org.veupathdb.lib.container.jaxrs.utils.ldap

import org.veupathdb.lib.container.jaxrs.config.Options

object LDAPOptions {
  @get:JvmStatic
  var hosts: List<String>? = null
    private set

  @get:JvmStatic
  var baseDn: String? = null
    private set


  @JvmStatic
  fun initialize(opts: Options) {
    hosts = opts.ldapServers?.split(",")
    baseDn = opts.dbLookupBaseDn
  }
}
