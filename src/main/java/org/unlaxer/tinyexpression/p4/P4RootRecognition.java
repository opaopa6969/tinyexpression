package org.unlaxer.tinyexpression.p4;

import java.util.function.Supplier;

/**
 * Counts how often a P4 engine recognizes a whole source, so that a test can prove that one public
 * call reads its input once. Internal: not part of the supported API.
 */
public final class P4RootRecognition {
  private static final ThreadLocal<int[]> COUNT = new ThreadLocal<>();

  private P4RootRecognition() {}

  /** Called by each engine immediately before it recognizes a source. */
  public static void started() {
    int[] count = COUNT.get();
    if (count != null) count[0]++;
  }

  /** The recognitions that {@code call} starts on this thread, whether it returns or throws. */
  static int countDuring(Supplier<?> call) {
    int[] outer = COUNT.get();
    int[] count = new int[1];
    COUNT.set(count);
    try {
      call.get();
    } catch (RuntimeException rejected) {
      // A rejected source counts too.
    } finally {
      if (outer == null) COUNT.remove();
      else COUNT.set(outer);
    }
    return count[0];
  }
}
