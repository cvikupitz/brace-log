package dev.cv.bracelog.core.loggers;

import dev.cv.bracelog.LogEventBuilder;
import dev.cv.bracelog.LogLevel;
import dev.cv.bracelog.Logger;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Filter;
import java.util.logging.Handler;

public final class DefaultLogger extends Logger {

  private final List<Filter> logFilters = new ArrayList<>(1);
  private final List<Handler> handlers = new ArrayList<>(1);
  private final List<Logger> childLoggers = new ArrayList<>(1);
  private Logger parentLogger;

  @Override
  public LogEventBuilder atLevel(LogLevel logLevel) {
    return null;
  }

  @Override
  public LogEventBuilder atTrace() {
    return null;
  }

  @Override
  public LogEventBuilder atDebug() {
    return null;
  }

  @Override
  public LogEventBuilder atInfo() {
    return null;
  }

  @Override
  public LogEventBuilder atWarn() {
    return null;
  }

  @Override
  public LogEventBuilder atError() {
    return null;
  }

  @Override
  public void dispatch(
      LogLevel logLevel, CharSequence message, Throwable thrown, Object... params) {

    /**
     * TODO: Create a instance of MutableLogEvent Run any filters set for the logger Format the
     * message into a JSON string Loop through handlers, send message off if propagate property is
     * false, return. Otherwise, go to parent logger and repeat.
     */
  }
}
