package org.veupathdb.lib.container.jaxrs.config;

import org.veupathdb.lib.container.jaxrs.utils.SecretString

data class DbOptionsImpl(
  override val displayName: String,
  override val lookupCn: String?,
  override val host: String?,
  override val port: Int?,
  override val name: String?,
  override val user: String?,
  override val pass: SecretString?,
  override val poolSize: Int?,
  override val defaultFetchSize: Int?,
): DbOptions
