@file:JvmName("RequestContextUtil")

package org.veupathdb.lib.container.jaxrs.utils

import jakarta.ws.rs.container.ContainerRequestContext

fun ContainerRequestContext.findSubmittedParam(key: String) =
  headers?.getFirst(key) ?: uriInfo?.queryParameters?.getFirst(key)
