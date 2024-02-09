package util;

import java.lang.SecurityManager;
import java.security.Permission;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

import util.Timing;

/**
 * Unit tests objects.Coordinate
 */
public class TestTiming extends TestCase {

  // see NoExitSecurityManager
  private static final SecurityManager SM = System.getSecurityManager();

  /**
   * Custom SecurityManager to capture System.exit(1) calls and handle them as
   * Exceptions.
   */
  private class NoExitSecurityManager extends SecurityManager {
    public NoExitSecurityManager() {
      super();
    }

    @Override
    public void checkPermission(Permission perm) {
    }

    @Override
    public void checkPermission(Permission perm, Object context) {
    }

    @Override
    public void checkExit(int status) {
      super.checkExit(status);
      throw new RuntimeException(String.valueOf(status));
    }
  }

  @Override
  public void setUp() {
    System.setSecurityManager(new NoExitSecurityManager());
  }

  @Override
  public void tearDown() {
    // reset SecurityManager
    System.setSecurityManager(SM);
  }

  /**
   * Create the test case
   * 
   * @param testname name of the test case
   */
  public TestTiming(String testname) {
    super(testname);
  }

  /**
   * @return the suite of tests being tested
   */
  public static Test suite() {
    return new TestSuite(TestTiming.class);
  }

  public void testConstructor() {
    Timing e = new Timing();
    assertNotNull(e);
  }

  public void testPause() {
    long t0 = System.currentTimeMillis();
    Timing.pause(1);
    long dur = System.currentTimeMillis() - t0;

    // time won't be exactly 1 second due to function calls,
    // but will be within a close threshold
    assertTrue(dur >= 1000 && dur < 1100);
  }

  public void testInterrupt() throws Exception {
    // raise interrupt flag so InterruptedException is raised
    Thread.currentThread().interrupt();
    try {
      Timing.pause(1);
    } catch (RuntimeException e) {
      assertTrue(e.getMessage().equals("1"));
    }
  }
}
