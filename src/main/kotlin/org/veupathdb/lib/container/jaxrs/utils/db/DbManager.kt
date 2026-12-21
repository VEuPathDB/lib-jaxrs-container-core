package org.veupathdb.lib.container.jaxrs.utils.db

import org.veupathdb.lib.container.jaxrs.config.DbOptions
import org.veupathdb.lib.container.jaxrs.config.Options
import org.veupathdb.lib.container.jaxrs.config.makeAcctDBOptions
import org.veupathdb.lib.container.jaxrs.config.makeAppDBOptions
import org.veupathdb.lib.container.jaxrs.config.makeUserDBOptions
import org.veupathdb.lib.container.jaxrs.health.FgpDatabaseDependency
import org.veupathdb.lib.container.jaxrs.providers.DependencyProvider
import java.util.Objects

/**
 * Database Manager.
 *
 * Handles the connection to DatabaseInstances and provides singleton access to
 * them if needed.
 */
object DbManager {
  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    Database Instances                                                ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  private var acctDb: DatabaseInstance? = null
  private var appDb: DatabaseInstance? = null
  private var userDb: DatabaseInstance? = null


  fun newAccountDatabase(opts: Options): DatabaseInstance {
    if (Objects.nonNull(acctDb)) return acctDb!!

    return newDatabase(opts.makeAcctDBOptions()).also { acctDb = it }
  }

  val accountDatabase: DatabaseInstance
    /**
     * Gets the current account database connection or throws an exception if the
     * connection has not yet been established.
     */
    get() {
      check(!Objects.isNull(acctDb)) { String.format(ERR_NOT_INIT, "Account") }
      return acctDb!!
    }

  fun newApplicationDatabase(opts: Options): DatabaseInstance {
    if (Objects.nonNull(appDb)) return appDb!!

    return newDatabase(opts.makeAppDBOptions()).also { appDb = it }
  }

  val applicationDatabase: DatabaseInstance
    /**
     * Gets the current application database connection or throws an exception if
     * the connection has not yet been established.
     */
    get() {
      check(!Objects.isNull(appDb)) {
        String.format(
          ERR_NOT_INIT,
          "Application"
        )
      }
      return appDb!!
    }

  fun newUserDatabase(opts: Options): DatabaseInstance {
    if (Objects.nonNull(userDb)) return userDb!!

    return newDatabase(opts.makeUserDBOptions()).also { userDb = it }
  }

  val userDatabase: DatabaseInstance
    /**
     * Gets the current user database connection or throws an exception if the
     * connection has not yet been established.
     */
    get() {
      check(!Objects.isNull(userDb)) { String.format(ERR_NOT_INIT, "User") }
      return userDb!!
    }

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    Internal API                                                      ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  private fun newDatabase(opts: DbOptions): DatabaseInstance {
    val detail = ConnectionDetails(opts)
    val db = DatabaseInstance(detail.toFgpUtilConfig(), opts.displayName)

    val dependency = FgpDatabaseDependency(
      opts.displayName,
      detail.host,
      detail.port,
      db,
      db.platform.validationQuery,
    )

    DependencyProvider.register(dependency)
    DBPrometheus.register(opts.displayName, db)

    return db
  }

  private val ERR_NOT_INIT = ("Database.get%sDatabase() was"
  + " called before the database connection was initialized.")


  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    General Constants                                                 ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  const val DEFAULT_POOL_SIZE: Int = 20
  const val DEFAULT_FETCH_SIZE: Int = 200

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    Account Database                                                  ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  /**
   * Initialize a connection wrapper to the user account database.
   *
   * @param opts Configuration options
   *
   * @return the initialized DatabaseInstance
   */
  fun initAccountDatabase(opts: Options): DatabaseInstance {
    return newAccountDatabase(opts)
  }

  /**
   * Gets the current account database connection or throws an exception if the
   * connection has not yet been established.
   */
  @JvmStatic
  fun accountDatabase(): DatabaseInstance {
    return accountDatabase
  }

  fun hasAccountDatabase(): Boolean {
    return acctDb != null
  }

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    Application Database                                              ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  /**
   * Initialize a connection wrapper to the user account database.
   *
   * @param opts Configuration options
   *
   * @return the initialized DatabaseInstance
   */
  fun initApplicationDatabase(opts: Options): DatabaseInstance {
    return newApplicationDatabase(opts)
  }

  /**
   * Gets the current application database connection or throws an exception if
   * the connection has not yet been established.
   */
  fun applicationDatabase(): DatabaseInstance {
    return applicationDatabase
  }

  fun hasApplicationDatabase(): Boolean {
    return appDb != null
  }

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    User Database                                                     ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  /**
   * Initialize a connection wrapper to the user account database.
   *
   * @param opts Configuration options
   *
   * @return the initialized DatabaseInstance
   */
  fun initUserDatabase(opts: Options): DatabaseInstance {
    return newUserDatabase(opts)
  }

  /**
   * Gets the current user database connection or throws an exception if the
   * connection has not yet been established.
   */
  fun userDatabase(): DatabaseInstance {
    return userDb!!
  }

  fun hasUserDatabase(): Boolean {
    return userDb != null
  }
}
