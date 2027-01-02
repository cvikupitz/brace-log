package dev.cv.bracelog.core;

import dev.cv.bracelog.LogLevel;
import dev.cv.bracelog.Logger;
import dev.cv.bracelog.appender.Appender;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class LoggerContext implements Lifecycle {

  private volatile boolean hasStarted = false;
  private final Map<String, Logger> loggerRegistry = new ConcurrentHashMap<>();
  private volatile LogLevel rootLogLevel = LogLevel.WARN;

  @Override
  public synchronized void start() {

    if (hasStarted) {
      return;
    }

    /**
     * TODO:
     *   Read from properties files
     *   Read from JVM arguments
     *   Create the root logger, add it to registry
     */

    hasStarted = true;
  }

  @Override
  public boolean hasStarted() {
    return hasStarted;
  }

  @Override
  public void stop() {

    // Flush appenders and everything else...
  }

  public void reset() {

    /**
     *  Wipes all current configurations, detaches appenders, resets levels to defaults, and clears
     * the cache (or resets existing logger states). This is critical when reloading a modified
     * config file at runtime or resetting state between unit tests.
     */
  }

  public Map<String, Logger> getLoggers() {}
  public boolean loggerExists(String name) {}
  public Logger getOrCreateLogger(String name) {}

  public LogLevel getRootLevel() {}
  public Logger getRootLogger() {}
  public void setRootLogLevel(LogLevel logLevel) {}
  public void setLevel(String loggerName, LogLevel logLevel) {}

  public void addAppender(String loggerName, Appender appender) {}
}
