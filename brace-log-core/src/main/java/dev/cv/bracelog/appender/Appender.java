package dev.cv.bracelog.appender;

import dev.cv.bracelog.core.Lifecycle;
import dev.cv.bracelog.core.MutableLogEvent;

public interface Appender extends Lifecycle {

  void append(MutableLogEvent logEvent);
}
