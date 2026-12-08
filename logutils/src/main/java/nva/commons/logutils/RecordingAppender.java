package nva.commons.logutils;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

/** Keeps every appended log event in memory, so that tests can read them back. */
final class RecordingAppender extends AbstractAppender {

  private final List<LogEvent> recordedEvents = new CopyOnWriteArrayList<>();

  RecordingAppender(String name) {
    super(name, null, null, true, Property.EMPTY_ARRAY);
  }

  /** Stores an immutable copy, since Log4j can reuse the event object after this call. */
  @Override
  public void append(LogEvent event) {
    recordedEvents.add(event.toImmutable());
  }

  List<LogEvent> events() {
    return List.copyOf(recordedEvents);
  }

  void clear() {
    recordedEvents.clear();
  }
}
