# Module 03 — Dirty Checking, Flush and Rollback

**Goal:** distinguish Java state changes, SQL synchronization and transaction outcome.

## Run

```bash
mvn -pl hibernate exec:java -Dexec.mainClass="com.sabeer.database.hibernate.Main" -Dexec.args="3"
```

The example creates a temporary row, flushes INSERT and UPDATE, then rolls back both. It leaves the seed data unchanged.

## Dirty checking

```java
Booking booking = session.find(Booking.class, 1L);
booking.setAmount(booking.getAmount().add(new BigDecimal("10.00")));
// Hibernate detects the managed change and writes SQL on flush.
```

No explicit update method is needed for a managed entity.

## Flush is not commit

| Flush | Commit |
|---|---|
| Executes pending SQL | Completes the transaction successfully |
| Transaction remains active | Transaction ends |
| A later rollback can undo flushed changes | Makes committed changes durable |

```java
session.flush(); // SQL executes
tx.rollback();   // SQL changes are rolled back
```

## Practice

- Remove explicit `flush()` and inspect when SQL executes.
- Replace rollback with commit in a disposable experiment and verify the result.
- Explain why a setter does not guarantee an immediate database write.
