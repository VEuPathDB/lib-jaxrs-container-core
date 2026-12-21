package org.veupathdb.lib.container.jaxrs.utils

data class SecretString(val value: String) {
  override fun toString() = "***"
}