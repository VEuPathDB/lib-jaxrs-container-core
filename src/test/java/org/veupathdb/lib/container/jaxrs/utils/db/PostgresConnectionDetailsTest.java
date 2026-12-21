package org.veupathdb.lib.container.jaxrs.utils.db;

import org.gusdb.fgputil.db.platform.SupportedPlatform;
import org.junit.jupiter.api.Test;
import org.veupathdb.lib.container.jaxrs.config.DbOptionsImpl;
import org.veupathdb.lib.container.jaxrs.utils.SecretString;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PostgresConnectionDetailsTest {
  @Test
  public void fromOptionsRaw() {
    var opts = new DbOptionsImpl("displayName", null, "host", 123, "name", "user", new SecretString("pass"), 1, null);

    var bar = ConnectionDetailsUtil.newConnectionDetails(opts);

    assertEquals("name", bar.getDbName());
    assertEquals("host", bar.getHost());
    assertEquals("pass", bar.getPassword().getValue());
    assertEquals(1, bar.getPoolSize());
    assertEquals(123, bar.getPort());
    assertEquals("user", bar.getUser());

    var conf = ConnectionDetailsUtil.toFgpUtilConfig(bar);

    assertEquals(bar.getUser(), conf.getLogin());
    assertEquals(bar.getPassword().getValue(), conf.getPassword());
    assertEquals(SupportedPlatform.POSTGRESQL, conf.getPlatformEnum());
  }
}
