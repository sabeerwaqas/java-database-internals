# Module 02 — Persistence Context and Entity Lifecycle

**Goal:** see which entity changes Hibernate tracks.

## Entity states

| State | Meaning |
|---|---|
| Transient | New object; not associated with a Session |
| Managed | Session tracks it and can detect changes |
| Detached | No longer tracked by its original Session |
| Removed | Managed entity scheduled for deletion |

## Run

```bash
mvn -pl hibernate exec:java -Dexec.mainClass="com.sabeer.database.hibernate.Main" -Dexec.args="2"
```

The example creates its own temporary booking, checks identity, detaches it, changes the detached object, merges it, then deletes the demo row.

## Identity in one Session

```java
Booking first = session.find(Booking.class, id);
Booking second = session.find(Booking.class, id);
System.out.println(first == second); // true within this Session
```

Hibernate's persistence context maintains one managed instance for a given entity identity within that context.

## Detach vs merge

```java
session.detach(booking);           // no longer tracked
booking.setAmount(new BigDecimal("444.00"));
Booking managed = (Booking) session.merge(booking); // copy state into managed object
```

Use the object returned by `merge()`. The original object remains detached.

## Practice

- Remove the `detach()` call and observe the update.
- Call `clear()` and see how it affects all managed entities.
- Explain why `remove()` is not the same as `detach()`.
