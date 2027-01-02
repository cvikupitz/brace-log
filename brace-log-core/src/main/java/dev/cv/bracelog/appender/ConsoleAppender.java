package dev.cv.bracelog.appender;

import dev.cv.bracelog.core.MutableLogEvent;
import java.io.OutputStream;

public final class ConsoleAppender extends OutputStream implements Appender {

  @Override
  public void start() {}

  @Override
  public boolean hasStarted() {
    return false;
  }

  @Override
  public void append(MutableLogEvent logEvent) {}

  @Override
  public void stop() {}

  @Override
  public boolean hasStopped() {
    return false;
  }
}
