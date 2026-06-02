package bg.sofia.uni.fmi.mjt.eventbus;

import bg.sofia.uni.fmi.mjt.eventbus.events.Event;
import bg.sofia.uni.fmi.mjt.eventbus.exception.MissingSubscriptionException;
import bg.sofia.uni.fmi.mjt.eventbus.subscribers.Subscriber;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EventBusImpl implements EventBus {
    private Map<Class<? extends Event<?>>, Set<Subscriber<?>>> subscribers;
    private Map<Class<? extends Event<?>>, List<Event<?>>> eventLogs;

    public EventBusImpl() {
        this.subscribers = new HashMap<>();
        this.eventLogs = new HashMap<>();
    }

    @Override
    public <T extends Event<?>> void subscribe(Class<T> eventType, Subscriber<? super T> subscriber) {
        if (eventType == null || subscriber == null) {
            throw new IllegalArgumentException("Event type or/and subscriber is null!");
        }
        subscribers.putIfAbsent(eventType, new HashSet<>());
        subscribers.get(eventType).add(subscriber);

    }

    @Override
    public <T extends Event<?>> void unsubscribe(Class<T> eventType, Subscriber<? super T> subscriber) throws MissingSubscriptionException {
        if (eventType == null || subscriber == null) {
            throw new IllegalArgumentException("Event type or/and subscriber is null!");
        }
        if (!subscribers.containsKey(eventType) || !subscribers.get(eventType).contains(subscriber)) {
            throw new MissingSubscriptionException("Subscriber is missing!");
        }
        subscribers.get(eventType).remove(subscriber);
    }

    @Override
    public <T extends Event<?>> void publish(T event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null!");
        }
        if (subscribers.containsKey(event.getClass())) {
            for (Subscriber<?> s : subscribers.get(event.getClass())) {
                ((Subscriber<T>) s).onEvent(event);
            }
        }
        eventLogs.putIfAbsent((Class<? extends Event<?>>) event.getClass(), new ArrayList<>());
        eventLogs.get(event.getClass()).add(event);
    }

    @Override
    public void clear() {
        subscribers.clear();
        eventLogs.clear();
    }

    @Override
    public Collection<? extends Event<?>> getEventLogs(Class<? extends Event<?>> eventType, Instant from, Instant to) {
        if (eventType == null) {
            throw new IllegalArgumentException("Event type cannot be null!");
        }
        if (from == null || to == null) {
            throw new IllegalArgumentException("Start and/or end time cannot be null!");
        }
        List<Event<?>> result = new ArrayList<>();
        if (from.compareTo(to) == 0) {
            return result;
        }
        for (Event<?> e : eventLogs.getOrDefault(eventType, new ArrayList<>())) {
            if (!e.getTimestamp().isBefore(from) && e.getTimestamp().isBefore(to)) {
                result.add(e);
            }
        }
        return Collections.unmodifiableCollection(result);
    }

    @Override
    public <T extends Event<?>> Collection<Subscriber<?>> getSubscribersForEvent(Class<T> eventType) {
        if (eventType == null) {
            throw new IllegalArgumentException("Event type cannot be null!");
        }
        Collection<Subscriber<?>> result = new ArrayList<>();
        if (!subscribers.containsKey(eventType) || subscribers.get(eventType).isEmpty()) {
            return result;
        }
        for (Subscriber s : subscribers.get(eventType)) {
            result.add(s);
        }
        return Collections.unmodifiableCollection(result);
    }
}
