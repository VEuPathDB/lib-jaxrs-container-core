package org.veupathdb.lib.container.jaxrs.model

import org.json.JSONObject

/**
 * Interface for container core users serves two purposes:
 * 1. Allows services using this library to not directly depend on oauth2 client code
 * 2. Allows future container-core-specific fields to be added
 */
interface UserInfo: org.gusdb.oauth2.client.veupathdb.UserInfo {
  class UserInfoImpl(json: JSONObject): org.gusdb.oauth2.client.veupathdb.UserInfoImpl(json), UserInfo
}
