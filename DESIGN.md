## Design

A modern Java logging library follows a pipeline architecture that separates where logs come from, how they are processed, and where they end up.
Structuring your library around the following core interfaces and abstractions keeps the core lightweight, extensible, and easy to bridge to SLF4J later.

### 1. The Data Model (LogEvent)

Before defining behavior, define the core data structure that flows through your system.

• LogEvent: An immutable object (or interface) representing a single log entry. It captures the timestamp, log level, logger name, thread name, raw message template (without interpolation), formatted message (with interpolation), arguments, Throwable (if any), and contextual key-value pairs (MDC/tags).

### 2. Frontend / Ingestion Layer

This is the API that application developers interact with directly.

• Logger: The primary entry point for application code. Defines methods for checking enabled levels (isDebugEnabled(), etc.) and emitting logs (info(...), error(...), or a fluent builder).

• LoggerFactory / LoggerContext: Manages the lifecycle, configuration, and retrieval of Logger instances, usually organized in a dot-separated hierarchy (e.g., com.app is the parent of com.app.service).

• Level: Represents severity (e.g., TRACE, DEBUG, INFO, WARN, ERROR), typically implemented as an Enum or comparable value object to allow fast integer-based threshold checks.

### 3. Processing & Filtering Layer

Once a LogEvent is created, it passes through decision gates before any expensive I/O occurs.

• Filter: Evaluates a LogEvent and returns a decision (ACCEPT, DENY, or NEUTRAL). Filters can be attached globally, to specific loggers, or to individual outputs.

• ContextProvider (MDC): An abstraction (usually backed by ThreadLocal or ScopedValue in newer Java versions) that injects thread-bound metadata—like requestId or userId—into every LogEvent automatically.

### 4. Formatting Layer

Decouples the data of a log from its representation.

• Layout / Encoder: Transforms a LogEvent into a String or byte[]. Common implementations include:

• Pattern Layout: Formats logs into human-readable text using placeholders (%d [%t] %-5level %msg).

• Structured/JSON Layout: Serializes the event and its key-value pairs into JSON for log aggregators.

### 5. Output / Destination Layer

Handles the actual delivery of the formatted log to external systems.

• Appender / Handler: Takes a LogEvent, uses a Layout to format it, and writes it to a destination (Console, File, Rolling File, HTTP endpoint, etc.).

• AsyncAppender (Decorator): A specialized appender that wraps other appenders, placing LogEvents onto a non-blocking queue (like a ring buffer or BlockingQueue) so application threads don't stall on slow disk or network I/O.

### 6. Configuration & Lifecycle Layer

Ties all the components together dynamically.

• Lifecycle: A base interface (start(), stop(), isStarted()) implemented by appenders, filters, and contexts to ensure resources (like file handles and background threads) are cleanly opened and flushed on shutdown.

• Configurator: Parses configuration sources (files, environment variables, or programmatic builders) to instantiate appenders, attach filters, and set log levels on the LoggerContext.

### How Data Flows Through the Architecture

1. Call: App invokes Logger.info("User {} logged in", userId).
2. Level Check: Logger checks if INFO is enabled for its hierarchy node (fast fail if disabled).
3. Capture: Logger creates a LogEvent and pulls metadata from the ContextProvider.
4. Filter: Global and logger-level Filters inspect the LogEvent.
5. Dispatch: Logger passes the LogEvent to all attached Appenders.
6. Format & Write: Each Appender runs its own Filters, uses its Layout to serialize the LogEvent to bytes, and writes to the target stream.

## High-Level Overview Design

Targeting Java 8 with a JSON-only focus is a great sweet spot: skipping generic pattern-parsing engines removes a massive amount of complexity, and designing your interfaces around zero-allocation / low-garbage patterns from day one will make your later performance tuning much easier without breaking your API.
Because you want to start simple and scale to extreme speed later, your interfaces should pass reusable buffers rather than returning newly allocated String or byte[] objects.

### 1. Core Data & Buffer Abstractions

To avoid Garbage Collection (GC) pauses later, design your pipeline around mutable, reusable objects rather than immutable ones.

• MutableLogEvent: Instead of allocating a new LogEvent per log call, pass a mutable event interface through the pipeline.

• Lifecycle: Populated on the caller thread, read by synchronous appenders (or copied into a ring buffer for async appenders), and then cleared/recycled.

• Fields: Timestamp (long epoch millis), Level, logger name (String), thread name (String), message template (String), parameter array (Object[]), Throwable, and a key-value structure for MDC/structured arguments.

• ByteBufferDestination / LogBuffer: An abstraction wrapping a reusable ByteBuffer or byte[] + StringBuilder.

• Why: Passing a target buffer down the chain lets your JSON serializer write directly into destination memory without intermediate String allocations.

### 2. Frontend & Context Interfaces

• Logger: Keep the interface lean. Include standard level checks (isInfoEnabled()), message methods, and an overload or fluent builder for structured key-value pairs (since JSON is your primary output).

• LoggerContext: Acts as the central registry. Holds the root configuration, maps logger names to Logger instances, and manages the Lifecycle of all active appenders.

• ContextMap (MDC): In Java 8, this is backed by ThreadLocal.

• Performance Tip: Design the interface to expose a forEach(BiConsumer<String, String>) method rather than Map<String, String> getCopyOfContextMap(). This lets your JSON serializer iterate over thread-local keys without allocating a defensive HashMap copy on every log event.

### 3. JSON-Only Formatting Layer

Since you are only supporting JSON, you don't need a generic Layout engine. You can build a purpose-built, zero-dependency JSON encoder.

• JsonEncoder: Takes a MutableLogEvent and writes escaped JSON directly into a LogBuffer (ending with a newline \n for NDJSON / JSON Lines compatibility).

• JsonFieldContributor (Optional Plugin Interface): Allows modular customization of the JSON payload (e.g., one contributor writes "timestamp", another writes "level", another writes "mdc", and another serializes stack traces as JSON arrays).

### 4. Output & Appender Layer

• Appender: A simple interface with append(MutableLogEvent event) and Lifecycle methods (start(), stop()).

• OutputStreamAppender (Base Abstraction): Handles locking/synchronization, invokes the JsonEncoder to populate a thread-local or pooled LogBuffer, and flushes the bytes to a Java OutputStream.

• Console Appender: Wraps System.out or System.err (prefer FileDescriptor.out via FileOutputStream for better performance than System.out's synchronized PrintStream).

• Rolling File Appender: Wraps a FileOutputStream paired with a RollingPolicy interface.

• Socket Appender: Wraps a Socket's OutputStream with a reconnection strategy (e.g., exponential backoff) when the remote collector drops.

### 5. Rolling Policy & Async Interfaces

• RollingPolicy: Decides when to rotate logs and handles file naming/cleanup.

• isTriggeringEvent(long currentTime, long currentFileSize): Checked before writing bytes.

• rollover(): Closes the active stream, renames/compresses the old file (e.g., GZIP on a background thread), and opens a new stream.

• AsyncDispatcher (or AsyncAppender): Wraps one or more slow appenders (like File or Socket).

• Phase 1 (Simple): Backed by Java's ArrayBlockingQueue and a single consumer thread.

• Phase 2 (Extreme Speed): Swap the queue implementation for a lock-free Ring Buffer (like the LMAX Disruptor pattern), pre-allocating MutableLogEvent slots at startup for true zero-GC logging.

### Recommended Build Order (Simple → Fast)

1. V1 (Working Prototype): Build Logger, MutableLogEvent, a basic JsonEncoder (using StringBuilder), and ConsoleAppender.
2. V2 (Production Features): Add ContextMap (MDC), RollingFileAppender (size/time-based), and the slf4j-api provider bridge.
3. V3 (High Throughput): Add AsyncAppender with a Ring Buffer, SocketAppender, and optimize JsonEncoder to write directly to ByteBuffers without StringBuilder or temporary object allocations.

## How to make this Zero GC?

You hit the nail on the head with that last question: "Are we creating an array of reusable log events that cycle through logs?"
Yes! Depending on whether you are logging synchronously or asynchronously, zero-GC libraries use two specific techniques so you never call new LogEvent() during normal application execution:
1. Synchronous Logging: Uses a single ThreadLocal<MutableLogEvent> per application thread.
2. Asynchronous Logging: Pre-allocates a fixed array of MutableLogEvent objects at startup (a Ring Buffer) and overwrites them in a circle.
   Here is how both work in Java 8, with a concrete example.

### 1. What MutableLogEvent Looks Like

Instead of final fields set in a constructor, a MutableLogEvent has setters (or package-private fields) and a clear() method so it can be wiped clean after each log statement.

```java
public class MutableLogEvent {
    private long timestamp;
    private Level level;
    private String loggerName;
    private String threadName;
    private String messageTemplate;
    private Throwable thrown;

    // Reusable array for arguments instead of allocating Object[] via varargs
    private final Object[] parameters = new Object[10]; 
    private int parameterCount;

    // Reusable buffer to format the message without creating a String
    private final StringBuilder formattedMessage = new StringBuilder(256);

    public void populate(long timestamp, Level level, String loggerName, 
                         String threadName, String template, Object arg1, Object arg2, Throwable t) {
        this.timestamp = timestamp;
        this.level = level;
        this.loggerName = loggerName;
        this.threadName = threadName;
        this.messageTemplate = template;
        this.parameters[0] = arg1;
        this.parameters[1] = arg2;
        this.parameterCount = 2;
        this.thrown = t;
    }

    public void clear() {
        // Null out object references so we don't cause memory leaks!
        this.level = null;
        this.loggerName = null;
        this.messageTemplate = null;
        this.thrown = null;
        for (int i = 0; i < parameterCount; i++) {
            this.parameters[i] = null;
        }
        this.parameterCount = 0;
        this.formattedMessage.setLength(0); // Resets length without freeing the underlying char[]
    }
    
    // Getters...
}
```

### 2. How It Works Synchronously (ThreadLocal)

In synchronous mode, a thread logs a message, encodes it to JSON, writes it to the console/file, and finishes—all before the logger.info(...) method returns. Because a single thread can only execute one log statement at a time, it only needs one MutableLogEvent stored in a ThreadLocal.

```java
public class FastLogger {
    // One reusable instance per thread, created once when the thread first logs
    private static final ThreadLocal<MutableLogEvent> THREAD_EVENT = ThreadLocal.withInitial(MutableLogEvent::new);

    private final String name;
    private final Appender appender;

    public void info(String template, Object arg1, Object arg2) {
        // 1. Grab the thread's existing event (Zero allocation!)
        MutableLogEvent event = THREAD_EVENT.get();
        
        try {
            // 2. Overwrite its fields with current log data
            event.populate(
                System.currentTimeMillis(), 
                Level.INFO, 
                this.name, 
                Thread.currentThread().getName(), 
                template, arg1, arg2, null
            );

            // 3. Pass it down the pipeline (JsonEncoder reads it and writes bytes)
            appender.append(event);
            
        } finally {
            // 4. Wipe references so passed objects can be GC'd by the app
            event.clear();
        }
    }
}
```

Notice how info(String, Object, Object) avoids Java varargs (Object...). In Java, calling a varargs method secretly compiles to new Object[] { arg1, arg2 } on every call. Providing overloaded methods for 0, 1, 2, and 3 arguments eliminates that hidden array allocation.

### 3. How It Works Asynchronously (The Ring Buffer Array)

If you pass a ThreadLocal event to a background thread, you have a race condition: the application thread will call event.clear() while the background thread is still trying to write it to disk.
To solve this without allocating objects, you pre-allocate an array of MutableLogEvent objects when your library starts up:

```java
public class RingBufferAsyncAppender implements Appender {
    // Pre-allocated array of reusable events (power of 2 for fast modulo math)
    private final MutableLogEvent[] ringBuffer;
    private final int mask;

    private long producerIndex = 0; // Where app threads write
    private long consumerIndex = 0; // Where background I/O thread reads

    public RingBufferAsyncAppender(int bufferSize) {
        // e.g., bufferSize = 1024
        this.ringBuffer = new MutableLogEvent[bufferSize];
        this.mask = bufferSize - 1;
        
        // Allocate ALL event objects once at startup!
        for (int i = 0; i < bufferSize; i++) {
            this.ringBuffer[i] = new MutableLogEvent();
        }
    }

    @Override
    public void append(MutableLogEvent sourceEvent) {
        // 1. Claim the next slot in the circle (using atomic CAS in multi-threaded code)
        long seq = claimNextSequence(); 
        int slot = (int) (seq & mask); // Fast equivalent of: seq % bufferSize
        
        // 2. Copy data from the caller's ThreadLocal event into the Ring Buffer's event
        MutableLogEvent targetSlot = ringBuffer[slot];
        targetSlot.copyFrom(sourceEvent);
        
        // 3. Publish the slot so the background consumer thread knows it's ready
        publish(seq);
    }
}
```

The background thread runs a loop: it reads ringBuffer[consumerIndex & mask], encodes it to JSON, writes it to the rolling file, calls targetSlot.clear(), and increments consumerIndex. Once producerIndex reaches slot 1024, 1024 & 1023 wraps back around to slot 0 and reuses the very first object.

Two Subtle Gotchas to Watch Out For

1. Primitives Boxing: If a user calls logger.info("User {} paid {}", userId, amount) where userId is a primitive long or double, Java automatically boxes it into new Long(userId) when passing it as an Object. Advanced libraries offer primitive overloads (e.g., info(String msg, long arg1)) or unboxed builders (logger.atInfo().addKeyValue("userId", 123L).log()) to prevent autoboxing.
2. Mutable Arguments in Async Mode: If a user passes a mutable object (like a List or custom POJO) as an argument in async mode, modifying that object on the main thread before the background thread serializes it will log the modified state. Calling arg.toString() into the event's StringBuilder during copyFrom(...) prevents this.

## What about the strings within the mutable log event? Strings are immutable so wouldn't new log events create new String objects on the heap?

Zero-GC logging libraries avoid creating new String objects by either reusing existing String references that already live on the heap or bypassing String entirely in favor of mutable character/byte buffers.
Here is what actually happens to every String field inside MutableLogEvent:

### 1. Strings That Are Already Interned or Cached (Zero Allocation)

Most of the strings in a log event are not created during the log call—we just copy a pointer to an existing String:

• messageTemplate: When you write logger.info("User {} logged in", id), "User {} logged in" is a string literal. The JVM stores it once in the String Pool when the class loads. Passing it simply copies a 64-bit memory reference.

• loggerName: Created once when LoggerFactory.getLogger(MyClass.class) is called at startup, cached on the Logger instance, and reused forever.

• level: Enum constants (Level.INFO) and their string representations ("INFO") are allocated once at startup.

• threadName: Thread.currentThread().getName() returns a String already cached inside the java.lang.Thread object (unless your app dynamically renames threads on every request).

### 2. Dynamic Strings (Where String Is Replaced by StringBuilder)

What about dynamic text, like formatting "User {} logged in" with userId = 42, or logging a dynamic CharSequence?
If you called String.format(...) or msg.replace("{}", "42"), that would allocate new String objects on the heap. Instead:
• Inside MutableLogEvent: Instead of a String formattedMessage field, you keep a reusable StringBuilder formattedMessage = new StringBuilder(256).

• In Java 8, StringBuilder wraps a mutable char[] array.

• When formatting "User {} logged in" with 42, the formatter appends "User ", then appends the integer 42 (using StringBuilder.append(int), which writes ASCII digits directly into the char[] without creating a String), and then appends " logged in".

• When the event finishes, calling formattedMessage.setLength(0) resets the write cursor to 0 while keeping the underlying char[] allocated for the next log call.

• Accepting CharSequence instead of String: High-performance loggers (like Log4j2) add method overloads accepting CharSequence (which StringBuilder implements). If your application builds a dynamic message in its own reusable StringBuilder and passes it to logger.info(myStringBuilder), the logger reads the chars directly without ever converting it to a String.

### 3. Encoding to JSON Without Creating Strings

Even when serializing the MutableLogEvent into JSON, String is completely avoided:
1. Reading: Your JsonEncoder reads characters one by one from the String or StringBuilder using charAt(i) (which reads directly from the underlying char[] with zero allocations).
2. Escaping: If it sees a quote " or newline \n, it writes \" or \n straight into a reusable ByteBuffer (using UTF-8 byte math).
3. Writing: Once the JSON line is assembled in the ByteBuffer, it is flushed directly to the FileChannel or OutputStream.
   From the moment logger.info(...) is called to the moment JSON bytes hit the disk or socket, zero String objects are instantiated.

The One Exception: Numbers & Booleans in Standard Java 8

In Java 8, if a user calls Long.toString(12345L) or passes a String created by application code (like a newly generated UUID string from UUID.randomUUID().toString()), those allocations happen in application code before the logger is even invoked.
However, inside your logging library itself, using StringBuilder.append(long) and StringBuilder.append(double) ensures the library introduces zero additional string garbage of its own.

## how JsonEncoder converts CharSequence directly into UTF-8 bytes in a ByteBuffer without String.getBytes()

To keep your library clean and compatible with SLF4J later, separate your factory design into two parts: a static entry point (LoggerFactory) that application developers call, and a backend engine (LoggerContext / ILoggerFactory) that manages the logger hierarchy, configuration, and lifecycle.
Here are the method signatures for both interfaces.

### 1. LoggerFactory (Public Static Entry Point)

This is the lightweight facade developers interact with in their classes (e.g., LoggerFactory.getLogger(MyClass.class)).

```java
public final class LoggerFactory {

    // --- Core Retrieval Methods ---
    public static Logger getLogger(String name);
    public static Logger getLogger(Class<?> clazz);
    public static Logger getRootLogger();

    // --- Context & Lifecycle Management ---
    public static LoggerContext getLoggerContext();
    public static void shutdown(); // Flushes async buffers and closes file/socket handles
}
```

### 2. LoggerContext (The Backend Engine Interface)

This interface does the actual work behind LoggerFactory. Making it an interface (rather than putting state directly into static variables) allows you to easily swap configurations during unit tests or bind it directly to SLF4J's ILoggerFactory.
```java
public interface LoggerContext extends Lifecycle {

    // --- Logger Lookup & Hierarchy ---
    Logger getLogger(String name);
    Logger getRootLogger();
    Collection<Logger> getLoggers(); // Useful for runtime admin/inspection endpoints

    // --- Dynamic Level & Appender Configuration ---
    void setLevel(String loggerName, Level level);
    Level getEffectiveLevel(String loggerName);
    void addAppender(String loggerName, Appender appender);
    void addTurboFilter(TurboFilter filter);

    // --- Global Context / Metadata ---
    void putGlobalProperty(String key, String value); // e.g., "service"="billing", "env"="prod"
    void reset(); // Clears existing appenders/filters to reload configuration cleanly
}
```

### 3. Lifecycle (Base Interface)

Having LoggerContext and Appender extend a shared Lifecycle interface ensures clean resource management (like registering a JVM shutdown hook to flush your ByteBuffers before the process exits).

```java
public interface Lifecycle {
void start();
void stop();
boolean isStarted();
}
```

Design Tip for Your Hierarchy

In LoggerContext, store loggers in a ConcurrentHashMap<String, Logger>. When getLogger("com.myapp.service.UserService") is requested:
1. Check the map first (computeIfAbsent in Java 8 makes this atomic and thread-safe).
2. If absent, walk the dot-separated segments ("com", "com.myapp", "com.myapp.service") so each logger points to its parent node. That way, changing the log level on "com.myapp" dynamically updates all child loggers underneath it without scanning the entire map.

## Logger & Appender APIs

Here are the method signatures for both Logger and Appender, structured so you can start simple in V1 and seamlessly support zero-GC logging and SLF4J 2.0 later.

### 1. Logger Interface Signatures

Notice how the overloads avoid varargs (Object...) for common argument counts and include CharSequence alongside String to avoid heap allocations.

```java
public interface Logger {

    // --- Metadata ---
    String getName();
    Level getLevel();          // Explicitly set level (nullable if inherited from parent)
    Level getEffectiveLevel(); // Resolved level walking up the hierarchy

    // --- Level Guard Checks ---
    boolean isEnabled(Level level);
    boolean isTraceEnabled();
    boolean isDebugEnabled();
    boolean isInfoEnabled();
    boolean isWarnEnabled();
    boolean isErrorEnabled();

    // --- Standard Logging (0 to 3 args to avoid varargs Object[] allocation) ---
    void info(String message);
    void info(CharSequence message); // Zero-allocation support for reusable StringBuilders
    void info(String template, Object arg1);
    void info(String template, Object arg1, Object arg2);
    void info(String template, Object arg1, Object arg2, Object arg3);
    void info(String template, Object... args); // Fallback for 4+ arguments
    void info(String message, Throwable throwable);

    // --- Primitive Overloads (Prevents autoboxing int/long/double/boolean) ---
    void info(String template, int arg1);
    void info(String template, long arg1);
    void info(String template, double arg1);
    void info(String template, boolean arg1);

    // (Repeat the same pattern above for trace, debug, warn, and error)

    // --- Generic / Bridge Entry Point (Crucial for SLF4J AbstractLogger!) ---
    void log(Level level, Marker marker, String template, Object[] args, Throwable throwable);

    // --- Fluent Builder API (Great for JSON structured key-value fields) ---
    LogEventBuilder atLevel(Level level);
    LogEventBuilder atTrace();
    LogEventBuilder atDebug();
    LogEventBuilder atInfo();
    LogEventBuilder atWarn();
    LogEventBuilder atError();
}
```

### 2. LogEventBuilder Interface Signatures (For Structured JSON)

Since your library is JSON-only, giving users a fluent builder makes adding structured JSON fields effortless (and maps 1-to-1 to SLF4J 2.0's LoggingEventBuilder).

```java
public interface LogEventBuilder {
LogEventBuilder addMarker(Marker marker);
LogEventBuilder setCause(Throwable throwable);

    // Structured key-value pairs serialized directly as JSON fields
    LogEventBuilder addKeyValue(String key, String value);
    LogEventBuilder addKeyValue(String key, int value);
    LogEventBuilder addKeyValue(String key, long value);
    LogEventBuilder addKeyValue(String key, double value);
    LogEventBuilder addKeyValue(String key, boolean value);
    LogEventBuilder addKeyValue(String key, Object value);

    // Terminal operations
    void log();
    void log(String message);
    void log(String template, Object arg1);
    void log(String template, Object arg1, Object arg2);
    void log(String template, Object... args);
}
```
(Tip for V1: You can implement LogEventBuilder using a ThreadLocal builder instance—and return a singleton NoOpLogEventBuilder when isEnabled(level) is false so disabled log calls do zero work.)

### 3. Appender Interface Signatures

Keep Appender focused strictly on receiving a MutableLogEvent, filtering it, and flushing it out.

```java
public interface Appender extends Lifecycle {

    String getName();

    // --- Core Pipeline Method ---
    void append(MutableLogEvent event);

    // --- Appender-Level Filtering ---
    void addFilter(Filter filter);
    void clearFilters();
    Filter.Result evaluateFilters(MutableLogEvent event);

    // --- Error Handling & Flushing ---
    void flush(); // Forces buffered bytes out to disk/socket
    void setErrorHandler(AppenderErrorHandler errorHandler); // Handles disk-full or broken socket exceptions without crashing the app
}
```

### Why the log(Level, Marker, String, Object[], Throwable) Signature Matters
When you later build your SLF4J 2.0 adapter, SLF4J's AbstractLogger funnels every single SLF4J method (info, debug, error, markers, fluent API) into one method called handleNormalizedLoggingCall(...). Having that exact log(...) method on your Logger interface means your SLF4J bridge will be roughly 10 lines of glue code.
