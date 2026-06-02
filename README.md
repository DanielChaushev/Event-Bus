# Event Bus

A Java implementation of the Event Bus architectural pattern built as a university assignment.
Demonstrates advanced use of Java Generics, collections, and the publish/subscribe design pattern.

## Structure

- `Event` — generic interface representing an event with timestamp, priority, source and payload
- `Payload` — generic interface representing the content of an event
- `Subscriber` — interface for components that react to events
  - `DeferredEventSubscriber` — stores events for later processing, iterable by priority then timestamp
- `EventBusImpl` — core implementation managing subscriptions, publishing and event logs

## How it works

Components subscribe to specific event types. When an event is published, all subscribers
for that type are notified via `onEvent`. `DeferredEventSubscriber` stores events instead
of processing them immediately, returning them sorted by priority (ascending) and timestamp (ascending).

## Notes

- No duplicate subscriptions per event type
- Event logs are queryable by type and time range
- Java Stream API and lambdas are not used
- Unchecked casts are documented with comments explaining type safety guarantees
