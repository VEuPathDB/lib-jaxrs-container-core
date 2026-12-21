package org.veupathdb.lib.container.jaxrs.utils.db;

import org.junit.jupiter.api.Test;
import org.veupathdb.lib.container.jaxrs.config.DbOptionsImpl;
import org.veupathdb.lib.container.jaxrs.utils.SecretString;

import static org.junit.jupiter.api.Assertions.*;

public class ConnectionDetailsTest
{
  @Test
  public void fromOptionsPostgres() {
    var foo = new DbOptionsImpl("displayName", null, "host", 123, "name", "user", new SecretString("pass"), 1, 10);

    var bar = ConnectionDetailsUtil.newConnectionDetails(foo);

    assertNotNull(bar);
    assertEquals("jdbc:postgresql://host:123/name", ConnectionDetailsUtil.makeJdbcString(bar));
  }
}
