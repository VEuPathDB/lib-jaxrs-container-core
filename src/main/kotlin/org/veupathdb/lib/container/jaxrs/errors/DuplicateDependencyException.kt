package org.veupathdb.lib.container.jaxrs.errors

class DuplicateDependencyException(name: String): RuntimeException(String.format(message, name)) {
  companion object {
    private const val message = "Attempted to set more than one dependency with the name %s"
  }
}
