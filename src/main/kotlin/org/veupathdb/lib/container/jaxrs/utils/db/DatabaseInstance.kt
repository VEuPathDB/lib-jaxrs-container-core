package org.veupathdb.lib.container.jaxrs.utils.db

import org.gusdb.fgputil.db.pool.ConnectionPoolConfig
import org.gusdb.fgputil.db.pool.DatabaseInstance

class DatabaseInstance(dbConfig: ConnectionPoolConfig, identifier: String): DatabaseInstance(dbConfig, identifier) {
  var isClosed: Boolean = false
    private set

  override fun close() {
    this.isClosed = true
    super.close()
  }
}
