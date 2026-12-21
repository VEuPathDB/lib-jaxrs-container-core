@file:JvmName("OptionsUtil")
package org.veupathdb.lib.container.jaxrs.config

fun Options.makeAppDBOptions(): DbOptions = DbOptionsImpl(
  displayName = "app-db",
  lookupCn = appDbLookupCn,
  host = appDbHost,
  port = appDbPort,
  name = appDbName,
  user = appDbUser,
  pass = appDbPass,
  poolSize = appDbPoolSize,
  defaultFetchSize = appDbFetchSize,
)

fun Options.makeAcctDBOptions(): DbOptions = DbOptionsImpl(
  displayName = "acct-db",
  lookupCn = acctDbLookupCn,
  host = acctDbHost,
  port = acctDbPort,
  name = acctDbName,
  user = acctDbUser,
  pass = acctDbPass,
  poolSize = acctDbPoolSize,
  defaultFetchSize = acctDbFetchSize,
)

fun Options.makeUserDBOptions(): DbOptions = DbOptionsImpl(
  displayName = "user-db",
  lookupCn = userDbLookupCn,
  host = userDbHost,
  port = userDbPort,
  name = userDbName,
  user = userDbUser,
  pass = userDbPass,
  poolSize = userDbPoolSize,
  defaultFetchSize = userDbFetchSize,
)
