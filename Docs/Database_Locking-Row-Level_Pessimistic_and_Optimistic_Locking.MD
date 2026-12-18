# Database Locking: Row-Level, Pessimistic and Optimistic Locking

## 1. Oracle Row-Level Locking

When we execute an `UPDATE` statement in Oracle, the database automatically locks the affected row.

### Example

```sql
UPDATE CASE_SEQUENCE_CONFIG
SET LAST_DIGIT = LAST_DIGIT + 1
WHERE SEQUENCE_NAME = 'PO';
```

### How it works

1. User A updates the PO counter.
2. Oracle locks the affected row.
3. User B tries to update the same row.
4. User B must wait until User A commits or rolls back.
5. Once User A completes the transaction, the lock is released.
6. User B can now proceed.

This is called **database-level row locking**.

**Important:** You don't need to write special locking code to get this default behavior. Oracle automatically manages row-level locks during updates.

---

## 2. Pessimistic Locking

Pessimistic locking is an approach where the application explicitly requests a database lock because it expects concurrent modifications.

### Example

In Spring Data JPA:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT c FROM CaseDetails c WHERE c.caseId = :caseId")
Optional<CaseDetails> findByCaseIdForUpdate(String caseId);
```

This tells the database to lock the selected record for the transaction.

### How it works

1. User A requests a record with a pessimistic lock.
2. Oracle locks the selected row.
3. User B tries to acquire a conflicting lock on the same row.
4. User B must wait until User A commits or rolls back.
5. The lock is released after the transaction finishes.

**Key point:** Pessimistic locking uses the database's locking mechanism. Oracle generally implements this using row-level locks.

---

## 3. Optimistic Locking

Optimistic locking works differently.

Instead of making users wait for a lock, it uses a version number to detect whether another user has modified the record.

### Example: Pay Order Case

Suppose two CPC employees open the same Pay Order case.

Initially, the record has:

```text
CASE_ID: CASEPO000101
STATUS: PENDING
VERSION: 1
```

### How it works

1. User A reads the case. Version = 1.
2. User B reads the same case. Version = 1.
3. User A updates the status to APPROVED.
4. The version becomes 2.
5. User B tries to update the status to REJECTED using the old version (1).
6. Hibernate detects that the version has changed.
7. User B's update is rejected.

### Implementing Optimistic Locking in JPA

Use the `@Version` annotation.

```java
@Entity
@Table(name = "CASE_DETAILS")
public class CaseDetails {

    @Id
    private String caseId;

    private String caseType;

    private String customerName;

    @Version
    private Integer version;
}
```

Hibernate automatically:

- Checks the version before updating.
- Increments the version after a successful update.
- Detects concurrent modifications.
- Throws an optimistic locking exception when another transaction has already modified the record.

Common exceptions:

```java
OptimisticLockException
```

or Spring's translated exception:

```java
ObjectOptimisticLockingFailureException
```

---

## 4. Difference Between the Three Concepts

| Feature | Oracle Row-Level Locking | Pessimistic Locking | Optimistic Locking |
|---|---|---|---|
| Meaning | Database locking mechanism | Lock-based strategy | Version-based strategy |
| Locking | Oracle automatically locks affected rows during updates | Application explicitly requests a lock | No lock is held while simply reading |
| Conflict handling | Competing updates wait | Competing lock requests wait | Conflicts are detected during updates |
| Main purpose | Maintain database consistency | Prevent simultaneous conflicting modifications | Detect outdated modifications |
| Java/JPA | Automatic database behavior | `PESSIMISTIC_WRITE` | `@Version` |
| Example | SQL `UPDATE` | JPA `@Lock` | JPA `@Version` |

---

## 5. How All Three Concepts Are Related

### A. Database Locking

The actual mechanism used by the database to coordinate concurrent operations.

### B. Pessimistic Locking

A lock-based approach.

The application requests a lock, and the database makes competing operations wait.

### C. Optimistic Locking

A version-based approach.

The application checks a version during updates and rejects conflicting changes.

### Relationship

```text
                  Database Locking
                         |
             -------------------------
             |                       |
       Pessimistic              Optimistic
         Locking                  Locking
             |                       |
       Lock the row            Check version
             |                       |
       Other users wait        Detect conflicts
```

**Important distinction:** Pessimistic locking and Oracle row-level locking are closely related, but they are not exactly the same concept.

Oracle row-level locking is a database mechanism. Pessimistic locking is a strategy that uses this mechanism.

Optimistic locking uses version checks to detect concurrent modifications.

---

## 6. Where Do These Concepts Apply in the Pay Order Project?

### Scenario A: Generating Case IDs

Suppose two users simultaneously create Pay Order cases.

Your `CASE_SEQUENCE_CONFIG` table maintains the PO counter.

Example:

```sql
UPDATE CASE_SEQUENCE_CONFIG
SET LAST_DIGIT = LAST_DIGIT + 1
WHERE SEQUENCE_NAME = 'PO';
```

Oracle automatically locks the affected row.

- User A updates the counter.
- User B tries to update the same counter.
- User B waits until User A completes the transaction.
- User B then updates the counter.

This relies on Oracle's automatic row-level locking.

### Scenario B: Updating Pay Order Cases

Suppose two CPC employees open the same case.

Initially:

```text
CASE_ID: CASEPO000101
STATUS: PENDING
VERSION: 1
```

- Employee A changes the status to `APPROVED`.
- Employee B changes the status to `REJECTED`.
- Employee A saves first.
- The version changes from 1 to 2.
- Employee B tries to save using version 1.
- The system detects the conflict and rejects Employee B's update.

Here, optimistic locking using `@Version` can prevent employees from accidentally overwriting each other's changes.

---

## 7. Important Points to Remember

- **Oracle Row-Level Locking:** Oracle automatically locks affected rows during database updates.
- **Pessimistic Locking:** Lock first, then work.
- **Optimistic Locking:** Work first, check for conflicts when saving.
- **`PESSIMISTIC_WRITE`:** Used in JPA to explicitly request a database lock.
- **`@Version`:** Used in JPA to implement optimistic locking.
- **`COMMIT`:** Saves transaction changes and releases transaction locks.
- **`ROLLBACK`:** Reverses uncommitted changes and releases transaction locks.

### Final Takeaway

Pessimistic and optimistic locking are two different strategies for handling concurrent changes.

Oracle row-level locking is a database mechanism. Pessimistic locking uses that mechanism, while optimistic locking primarily detects conflicts using version checks.

In your Pay Order project:

- **Case ID generation:** Relies on Oracle's automatic row-level locking.
- **Case updates:** Can use optimistic locking to prevent employees from accidentally overwriting each other's changes.
