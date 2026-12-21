package org.veupathdb.lib.container.jaxrs.providers

import org.veupathdb.lib.container.jaxrs.config.Options

object OptionsProvider {
  private var optionsInstance: Options? = null

  private var provider: () -> Options = ::Options

  val options: Options
    get() {
      if (optionsInstance == null)
        optionsInstance = provider()

      return optionsInstance!!
    }

  @JvmStatic
  fun setProvider(prov: () -> Options) {
    if (optionsInstance != null)
      throw IllegalStateException(
        "attempted to change options instance factory after options have already been initialized"
      )

    provider = prov
  }
}
