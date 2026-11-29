# Module 01 — Mapping and CRUD

**Goal:** map the existing `bookings` table and perform CRUD using Hibernate.

## Mapping

`Booking.java` maps the table. The column names and constraints must match the database schema.

```java
@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    protected Booking() {}
}
```

## Run

From the repository root:

```bash
docker compose up -d
mvn -pl hibernate -am compile
mvn -pl hibernate exec:java -Dexec.mainClass="com.sabeer.database.hibernate.Main" -Dexec.args="1"
```

Module 01 inserts a temporary booking, reads it, changes its amount, then deletes it. Watch the SQL generated for each step.

## What to notice

- `@Entity` makes the class persistable.
- `@Table` and `@Column` map Java fields to the existing schema.
- `persist()` schedules/executes an insert; the exact timing depends on identifier generation and flush.
- Updating a managed entity is detected automatically—there is no `update()` method.
- `remove()` marks a managed entity for deletion; SQL may execute at flush.

## Practice

1. Change the customer name and inspect the UPDATE.
2. Map another column only after the schema has it.
3. Compare the SQL with the JDBC module.

The code is in `src/main/java/com/sabeer/database/hibernate/Booking.java` and `Main.java`.
