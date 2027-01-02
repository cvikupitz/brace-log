package dev.cv.bracelog;

import dev.cv.bracelog.core.LoggerContext;

/**
 * A factory used for retrieving and creating {@link Logger} instances.
 */
public final class LoggerFactory {

  private LoggerFactory() {
    // No instantiation allowed
  }

  // Singleton instance to the logger context
  private static LoggerContext loggerCtx = null;

  /**
   * Lazy method to instantiate the instance of {@link LoggerContext} when requested, and returns it
   * on demand for subsequent calls.
   *
   * @return The logger context object.
   */
  private static LoggerContext getContext() {

    if (loggerCtx == null) {
      loggerCtx = new LoggerContext();
      loggerCtx.start();
    }

    return loggerCtx;
  }

  /**
   * Fetches and returns an instance of {@link Logger} with the provided name. If one with this name
   * does not currently exist, then it is created with the default/global logger configuration
   * properties.
   *
   * @param name The name of the logger to retrieve.
   * @return The logger instance (existing or brand new if did not exist before).
   * @throws IllegalArgumentException If the name is null, empty, or blank.
   */
  public static Logger getLogger(String name) {

    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Logger name parameter cannot be null, empty, or blanks!");
    }
    return getContext().getOrCreateLogger(name);
  }

  /**
   * Fetches and returns an instance of {@link Logger} associated with the specified class. If one
   * does not currently exist for this class, then it is created with the default/global logger
   * configuration properties.
   *
   * <p>The name of the logger associated with a class is simply the class canonical name. For
   * example, a class named {@code BookService} that resides in the package {@code
   * com.dev.example.repository} will have one logger instance associated with it or created for it
   * with the package and class name in typical Java canonical format as returned from {@link
   * Class#getCanonicalName()}, which in this example would be {@code
   * com.dev.example.repository.BookService}.
   *
   * @param clazz The class's logger to retrieve.
   * @return The logger instance (existing or brand new if did not exist before).
   * @throws IllegalArgumentException If the class is null.
   */
  public static Logger getLogger(Class<?> clazz) {

    if (clazz == null) {
      throw new IllegalArgumentException("Class parameter cannot be null!");
    }
    String name = clazz.getCanonicalName();
    return getContext().getOrCreateLogger(name);
  }
}
