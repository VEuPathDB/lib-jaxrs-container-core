package org.veupathdb.lib.container.jaxrs.health

abstract class AbstractDependency protected constructor(
  override val name: String,
): Dependency
