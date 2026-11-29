# Hibernate — Practical ORM Learning Track

Learn Hibernate by running small examples against the repository's MariaDB bookings table and inspecting the SQL.

## Modules

1. [Mapping and CRUD](./module-01/README.md) — map an entity, insert, read, update and delete.
2. [Persistence context and entity lifecycle](./module-02/README.md) — managed vs detached state, identity, detach and merge.
3. [Dirty checking, flush and rollback](./module-03/README.md) — observe SQL timing and transaction outcomes.

## Run the examples

From the repository root:

```bash
cp .env.example .env
docker compose up -d
mvn -pl hibernate -am compile
mvn -pl hibernate exec:java -Dexec.mainClass="com.sabeer.database.hibernate.Main" -Dexec.args="1"
```

Pass module `2` or `3` to run the other examples. Each module is implemented in the same small entry point so the behavior is easy to compare. The examples use the existing `bookings(id, customer_name, amount)` table; no schema changes are required.

## Requirements

- Java 17+
- Maven
- Docker Compose and the shared MariaDB container

## Learning rules

- Always inspect the generated SQL.
- ORM does not replace SQL, schema design or transaction knowledge.
- Use migrations for schema changes; do not use Hibernate schema generation against valuable data.
- Keep examples small and clean up rows they create.
- All examples are original learning code, not employer/client code.
