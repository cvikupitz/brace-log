package dev.cv.bracelog.core;

public interface Lifecycle {

  void start();

  boolean hasStarted();

  void stop();
}
