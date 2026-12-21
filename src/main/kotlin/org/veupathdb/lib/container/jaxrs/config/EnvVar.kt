package org.veupathdb.lib.container.jaxrs.config

@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class EnvVar(
  val name: String,
  val aliases: Array<String> = [],
)
