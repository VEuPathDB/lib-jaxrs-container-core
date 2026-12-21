package org.veupathdb.lib.container.jaxrs.health;

import org.gusdb.fgputil.db.pool.DatabaseInstance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.veupathdb.lib.container.jaxrs.health.Dependency.Status;
import org.veupathdb.lib.container.jaxrs.health.Dependency.TestResult;
import org.veupathdb.lib.container.jaxrs.providers.DependencyProvider;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DependencyProviderTest {

  @BeforeEach
  void setUp() {
    DependencyProvider.shutDown();
  }

  @Test
  void register() throws Exception {
    var mockDb = mock(DatabaseInstance.class);

    var dep1 = new FgpDatabaseDependency("foo", "", 123, mockDb, "SELECT 1");
    var dep2 = new FgpDatabaseDependency("foo", "", 123, mockDb, "SELECT 1");

    DependencyProvider.register(dep1);

    var f = DependencyProvider.INSTANCE.getClass().getDeclaredField("dependencies");
    f.setAccessible(true);

    @SuppressWarnings("unchecked")
    var foo = (Map<String, Dependency>) f.get(DependencyProvider.INSTANCE);

    assertSame(foo.get("foo"), dep1);

    assertThrows(RuntimeException.class, () -> DependencyProvider.register(dep2));
    DependencyProvider.shutDown();
  }

  @Test
  void testDependencies() {
    var dep = mock(FgpDatabaseDependency.class);
    var val = new TestResult(dep, false, Status.ONLINE);
    when(dep.getName()).thenReturn("foo");
    when(dep.test()).thenReturn(val);

    DependencyProvider.register(dep);
    var res = DependencyProvider.testDependencies();
    assertSame(res.getFirst(), val);
    DependencyProvider.shutDown();
  }

  @Test
  void shutDown() {
    var dep1 = mock(FgpDatabaseDependency.class);
    var dep2 = mock(FgpDatabaseDependency.class);

    when(dep1.getName()).thenReturn("foo");
    when(dep2.getName()).thenReturn("bar");

    doThrow(new Exception()).when(dep2).close();

    DependencyProvider.register(dep1);
    DependencyProvider.register(dep2);
    DependencyProvider.shutDown();

    verify(dep1).close();
    verify(dep2).close();
  }
}
