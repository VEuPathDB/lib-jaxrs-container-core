package org.veupathdb.lib.container.jaxrs.server

import org.glassfish.grizzly.http.server.HttpServer
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory

import jakarta.ws.rs.core.UriBuilder

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.veupathdb.lib.container.jaxrs.config.EnvOptionsLoader
import org.veupathdb.lib.container.jaxrs.config.Options
import org.veupathdb.lib.container.jaxrs.health.Dependency
import org.veupathdb.lib.container.jaxrs.providers.*
import org.veupathdb.lib.container.jaxrs.server.sanity.sanityCheck
import org.veupathdb.lib.container.jaxrs.utils.logging.Log
import org.veupathdb.lib.container.jaxrs.utils.db.DbManager
import org.veupathdb.lib.container.jaxrs.utils.ldap.LDAPOptions
import org.veupathdb.lib.container.jaxrs.utils.logging.LoggingVars
import org.veupathdb.lib.prom.PrometheusJVM

abstract class Server {
  companion object {
    private const val ERR_MULTI_SERVER = "Cannot create more than one instance of Server"

    private const val DEFAULT_PORT = 8080

    var instance: Server? = null
      private set
  }

  private val logger: Logger = LoggerFactory.getLogger(javaClass)

  private var useAcctDb = false
  private var useAppDb = false
  private var useUserDb = false
  private var checkUserQuerying = false

  private lateinit var resources: ContainerResources

  var grizzly: HttpServer? = null
    private set

  init {
    if (instance != null)
      throw IllegalStateException(ERR_MULTI_SERVER)

    PrometheusJVM.enable()
    Log.initialize()

    instance = this
  }

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    Override Points                                                   ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  /**
   * Creates a new Options object and returns it.
   *
   * @return newly created options object.
   */
  protected open fun newOptions(): Options = Options()

  protected open fun optionsLoader(): EnvOptionsLoader = EnvOptionsLoader()

  /**
   * Creates a new ContainerResources object which will be used to configure the
   * Grizzly [HttpServer].
   *
   * This method is called _after_ dependency and database initialization.
   *
   * @return newly created ContainerResources subclass.
   */
  protected abstract fun newResourceConfig(opts: Options): ContainerResources

  /**
   * Extension point for registering external dependencies.
   *
   * @return An array of dependencies to register with the [DependencyProvider].
   */
  protected open fun dependencies(): Array<Dependency> = emptyArray()

  /**
   * Called on server shutdown to perform any tasks assigned by the overriding
   * subclass.
   */
  protected open fun onShutdown() = Unit

  /**
   * Hook-point for performing tasks after the CLI/Environment configuration has
   * been parsed.
   *
   * This method will be called before the server is started and before any of
   * the built-in DB connections are established.
   */
  protected open fun postEnvParse(opts: Options) = Unit

  protected open fun postAcctDb() = Unit
  protected open fun postUserDb() = Unit
  protected open fun postAppDb() = Unit

  /**
   * Hook-point for performing tasks after the service has started up.
   */
  protected open fun postStartup() = Unit

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    Service Settings                                                  ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  /**
   * Enables access to the account database.  If this is set, the ACCT_DB_* cli
   * options or environment variables must be set.
   *
   * @return Updated server instance.
   */
  @Suppress("unused")
  protected fun enableAccountDB() = apply { useAcctDb = true }

  /**
   * Enables access to the application database.  If this is set, the ACCT_DB_*
   * cli options or environment variables must be set.
   *
   * @return Updated server instance.
   */
  @Suppress("unused")
  protected fun enableApplicationDB() = apply { useAppDb = true }

  /**
   * Enables access to the user database.  If this is set, the ACCT_DB_* cli
   * options or environment variables must be set.
   *
   * @return Updated server instance.
   */
  @Suppress("unused")
  protected fun enableUserDB() = apply { useUserDb = true }

  /**
   * Enables querying of users' data on the OAuth server by either user IDs or
   * by user emails.  If enabled, two additional configuration values are
   * required: oauth-client-id and oauth-client-secret
   *
   * @return Updated server instance.
   */
  @Suppress("unused")
  protected fun enableUserQuerying() = apply { checkUserQuerying = true }

  /*┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓*\
    ┃                                                                      ┃
    ┃    Server Methods                                                    ┃
    ┃                                                                      ┃
  \*┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛*/

  /**
   * Start up the HTTP server.
   *
   * @param cliArgs commandline arguments
   */
  @Suppress("unused")
  protected fun start(cliArgs: Array<String>) {
    logger.info("Starting server")
    OptionsProvider.setProvider(this::newOptions)

    val options = OptionsProvider.options
    optionsLoader().loadOptions(options)
    postEnvParse(options)

    // Initialize LDAP configuration.
    //
    // This must come before the DB initializations as they may depend on this
    // config.
    LDAPOptions.initialize(options)

    if (useAcctDb) {
      logger.info("Account DB Enabled")
      DbManager.initAccountDatabase(options)
      postAcctDb()
    }

    if (useAppDb) {
      logger.info("Application DB Enabled")
      DbManager.initApplicationDatabase(options)
      postAppDb()
    }

    if (useUserDb) {
      logger.info("User DB Enabled")
      DbManager.initUserDatabase(options)
      postUserDb()
    }

    if (checkUserQuerying) {
      logger.info("User Querying Enabled")
      // this method will throw an illegal configuration exception if required env is not present
      OAuthProvider.getOAuthConfig()
    }

    for (dep in dependencies())
      DependencyProvider.register(dep)

    val port = options.serverPort ?: DEFAULT_PORT

    Runtime.getRuntime().addShutdownHook(Thread(this::shutdown))

    resources = newResourceConfig(options)
    resources.sanityCheck(options)

    try {
      grizzly = GrizzlyHttpServerFactory.createHttpServer(
        UriBuilder.fromUri("//0.0.0.0").port(port).build(),
        resources
      )
      grizzly!!.start()
    } catch (e: Throwable) {
      logger.error("Could not start server.", e)
      Runtime.getRuntime().exit(1)
    }

    postStartup()

    logger.info("Server started.  Listening on port {}.", port)
  }

  private fun shutdown() {
    LoggingVars.setNonRequestThreadVars("term0")
    logger.info("Server shutting down.")
    onShutdown()
    grizzly?.shutdownNow()
    DependencyProvider.shutDown()
    logger.info("Server shut down.")
  }
}
