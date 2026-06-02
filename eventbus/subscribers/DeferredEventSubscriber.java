package bg.sofia.uni.fmi.mjt.eventbus.subscribers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import bg.sofia.uni.fmi.mjt.eventbus.events.Event;

public class DeferredEventSubscriber<T extends Event<?>> implements Subscriber<T>, Iterable<T> {
    private List<T> events = new ArrayList<>();

    public DeferredEventSubscriber() {
        this.events = new ArrayList<>();
    }

    /**
     * Store an event for processing at a later time.
     *
     * @param event the event to be processed
     * @throws IllegalArgumentException if the event is null
     */
    @Override
    public void onEvent(T event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null!");
        }
        events.add(event);
    }

    /**
     * Get an iterator for the unprocessed events. The iterator should provide the events sorted
     * by priority, with higher-priority events first (lower priority number = higher priority).
     * For events with equal priority, earlier events (by timestamp) come first.
     *
     * @return an iterator for the unprocessed events
     */
    @Override
    public Iterator<T> iterator() {
        List<T> sorted = new ArrayList<>(events);
        sorted.sort(new Comparator<T>() {
            @Override
            public int compare(T a, T b) {
                if (a.getPriority() != b.getPriority()) {
                    return Integer.compare(a.getPriority(), b.getPriority());
                }
                return a.getTimestamp().compareTo(b.getTimestamp());
            }
        });
        Iterator<T> iterat = sorted.iterator();
        return iterat;

    }

    /**
     * Check if there are unprocessed events.
     *
     * @return true if there are no unprocessed events, false otherwise
     */
    public boolean isEmpty() {
        return events.isEmpty();
    }

}