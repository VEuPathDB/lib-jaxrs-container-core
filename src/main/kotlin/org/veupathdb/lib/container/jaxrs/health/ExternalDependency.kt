package org.veupathdb.lib.container.jaxrs.health

import org.veupathdb.lib.container.jaxrs.utils.net.Pinger

abstract class ExternalDependency protected constructor(name: String): AbstractDependency(name) {
  var pinger: Pinger = Pinger()
}
