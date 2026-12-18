# Spring Boot `@Transactional` – PO Case Creation Flow

## 1. What Is `@Transactional`?

`@Transactional` tells Spring to treat database operations inside a method as part of one transaction.

Either all related operations succeed and get committed, or a failure causes them to be rolled back.

### Banking Example: Money Transfer

Suppose we transfer ₹1,000:

- Debit ₹1,000 from Account A.
- Credit ₹1,000 to Account B.

If the debit succeeds but the credit fails, we don't want the money to disappear.

Similarly, in your PO system:

- Generate a Case ID by incrementing the counter.
- Insert the case into `CASE_DETAILS`.

Both operations should succeed together.

## 2. Your Actual Code

```java
@Transactional
public String createCase(String caseType,
                         String customerName) {

    String sequenceName;

    if ("PO".equalsIgnoreCase(caseType)) {
        sequenceName = "PO";
    } else if ("DD".equalsIgnoreCase(caseType)) {
        sequenceName = "DD";
    } else {
        throw new IllegalArgumentException(
                "Invalid case type"
        );
    }

    String caseId =
            caseRepository.generateCaseId(sequenceName);

    caseRepository.saveCase(
            caseId,
            caseType,
            customerName
    );

    return caseId;
}
```

The annotation is above the method:

```java
@Transactional
public String createCase(...)
```

Spring manages the transaction for this method when it is called through the Spring service proxy.

## 3. What Happens When This Method Executes?

Suppose the PO counter is 100.

### Step 1: Transaction Starts

Spring begins a database transaction or joins an existing transaction.

### Step 2: Generate Case ID

Oracle counter:

```text
100 → 101
```

Generated Case ID:

```text
CASEPO000101
```

### Step 3: Insert Case

Java inserts the case:

```text
CASEPO000101, PO, Ram
```

### Step 4: Transaction Commits

Both database changes become permanent:

- Counter updated to 101.
- Case record inserted successfully.

**Important:** The counter update is not committed immediately when the procedure finishes.

It remains part of the current transaction until Spring commits it.

## 4. What If the Case Insertion Fails?

Imagine the following:

- Counter starts at 100.
- Oracle procedure increments it to 101.
- Oracle returns `CASEPO000101`.
- Java tries to insert the case.
- The insert fails due to a database error.

Without a shared transaction, the counter could remain 101 even though no case was created.

### With `@Transactional`

```text
Counter incremented: 100 → 101
            |
            v
Case ID generated: CASEPO000101
            |
            v
Case insertion fails
            |
            v
Spring rolls back transaction
            |
            v
Counter restored to 100
            |
            v
Case record not inserted
```

The counter update and case insertion are both undone.

The next successful request can generate `CASEPO000101` again.

## 5. How Does Spring Actually Do This?

Java code doesn't contain explicit `COMMIT` or `ROLLBACK` statements in this example.

So how does Spring manage it?

Spring uses a transaction manager connected to your database.

When the method is called through Spring's managed service bean:

1. Spring starts a transaction or joins an existing one.
2. Database operations through the same transaction-managed connection participate in it.
3. If the method completes successfully, Spring commits the transaction.
4. If a qualifying exception escapes the method, Spring rolls back the transaction.

For your JDBC implementation, Spring Boot configures a JDBC transaction manager or suitable transaction manager based on your setup.

Your `JdbcTemplate` participates in Spring-managed transactions when it uses the configured `DataSource`.

## 6. Does Every Exception Cause Rollback?

Not necessarily.

By default, Spring's `@Transactional` rolls back for:

- `RuntimeException`
- `Error`

It generally does not automatically roll back for checked exceptions.

### Example

```java
@Transactional
public void createCase() throws Exception {

    // Database operations

    throw new Exception("Some error");
}
```

A checked exception like `Exception` may not trigger rollback by default.

### Configure Rollback for All Exceptions

```java
@Transactional(rollbackFor = Exception.class)
public void createCase() throws Exception {

    // Database operations

    throw new Exception("Some error");
}
```

This tells Spring to roll back for checked exceptions too.

**In your current code:** `JdbcTemplate` database failures typically throw unchecked exceptions, so they trigger rollback by default.

## 7. Important for Your Oracle Procedure

Your procedure contains:

```sql
UPDATE CASE_SEQUENCE_CONFIG
SET LAST_DIGIT = LAST_DIGIT + 1
WHERE SEQUENCE_NAME = P_SEQUENCE_NAME
RETURNING LAST_DIGIT INTO V_LAST_DIGIT;
```

It does not contain:

```sql
COMMIT;
```

That is good for this workflow.

### Why?

Because you want Spring to control the transaction.

If you put a `COMMIT` inside your Oracle procedure, it could commit the counter update independently of the case insertion.

Then if Java's insert failed, the counter increment might not roll back.

**For this design, let Spring control the commit and rollback.**

## 8. Both Operations Must Share the Same Transaction

Your service calls:

```java
caseRepository.generateCaseId(sequenceName);
```

Then:

```java
caseRepository.saveCase(
    caseId,
    caseType,
    customerName
);
```

For rollback to work across both operations, they must participate in the same database transaction.

With your Spring Boot JDBC configuration, `JdbcTemplate` uses the Spring-managed `DataSource` connection, so this should work when both calls use that same `DataSource` and transaction manager.

## 9. Transaction Flow Diagram

```mermaid
flowchart TD
    A[User requests PO Case] --> B[Spring starts transaction]
    B --> C[Call Oracle procedure]
    C --> D[Increment counter]
    D --> E[Generate Case ID]
    E --> F[Insert case into CASE_DETAILS]
    F --> G{Insert successful?}
    G -->|Yes| H[Spring COMMIT]
    H --> I[Counter and Case record saved]
    G -->|No| J[Spring ROLLBACK]
    J --> K[Counter restored]
    J --> L[Case record not inserted]
```

## 10. Key Takeaways for Revision

- `@Transactional` manages database transaction boundaries.
- It groups multiple database operations into one transaction.
- Successful execution leads to commit.
- A qualifying exception leads to rollback.
- Oracle procedure updates can participate in Spring transactions.
- The procedure should not commit independently when Spring needs to control the entire workflow.
- `JdbcTemplate` participates in Spring-managed transactions when using the same configured `DataSource`.
- The counter increment and case insert must share the same transaction.
- By default, unchecked exceptions trigger rollback; checked exceptions generally need `rollbackFor` configuration.
- `@Transactional` works through Spring's transaction management, typically using a proxy.

## 11. Quick Interview / Revision Answer

**Q: What is `@Transactional` and how does it work in your PO Case creation flow?**

`@Transactional` is a Spring annotation used to manage database transactions.

In my PO Case creation flow, the service first calls an Oracle procedure to increment the counter and generate a Case ID. Then it inserts the case into `CASE_DETAILS`.

Both operations participate in the same Spring-managed transaction.

If both operations succeed, Spring commits the transaction. If the case insertion fails due to a qualifying exception, Spring rolls back the transaction, including the Oracle counter update.

This ensures that a Case ID counter increment is not permanently consumed when the corresponding case creation fails, provided both operations share the same transaction.
