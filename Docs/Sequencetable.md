# Oracle Case ID Generation Under Concurrent Users

## 1. The Problem: Two Users Generate Case IDs at the Same Time

Assume `CASE_SEQUENCE_CONFIG` contains the following row:

| SEQUENCE_NAME | FORMAT | LAST_DIGIT |
|---|---|---|
| PO | CASEPO | 100 |

Two bank employees submit PO case requests at nearly the same time:

- Employee A creates a case for Ram.
- Employee B creates a case for Sita.

Both requests call:

```sql
GENERATE_CASE_ID('PO', ...)
```

If the implementation is unsafe, both requests might read `LAST_DIGIT = 100`, increment it in application code, and generate the same ID:

`CASEPO000101`

Duplicate Case IDs are unacceptable in a banking system.

## 2. Why the Current Procedure Is Safe

The procedure uses this statement:

```sql
UPDATE CASE_SEQUENCE_CONFIG
SET LAST_DIGIT = LAST_DIGIT + 1
WHERE SEQUENCE_NAME = P_SEQUENCE_NAME
RETURNING LAST_DIGIT INTO V_LAST_DIGIT;
```

### What Oracle Does

1. Oracle finds the row matching `SEQUENCE_NAME`.
2. The `UPDATE` increments the value directly in the database.
3. Oracle obtains a row-level lock on the row being updated.
4. The updated value is returned into `V_LAST_DIGIT`.
5. Another transaction trying to update that same row must wait until the first transaction commits or rolls back.

The increment is atomic. Oracle performs the update as one database statement rather than allowing two sessions to separately read and calculate the same next value.

## 3. Scenario A: Employee A Commits Successfully

**Initial Counter: 100**

| Step | Employee A | Employee B |
|---|---|---|
| 1 | Updates counter: 100 → 101; holds row lock | |
| 2 | Gets CASEPO000101 | Tries to update same row and waits |
| 3 | Commits transaction | |
| 4 | Oracle releases A's row lock | B's update proceeds |
| 5 | | Updates latest counter: 101 → 102 |
| 6 | | Gets CASEPO000102 |

**Result:**

- Employee A gets `CASEPO000101`.
- Employee B gets `CASEPO000102`.

The same counter row is updated one transaction at a time.

## 4. Scenario B: Employee A Fails and Rolls Back

Assume A's Case ID is generated, but the insert into `CASE_DETAILS` fails.

If the procedure's counter update and the case insert are part of the **same database transaction**:

1. A increments the counter: 100 → 101.
2. A receives `CASEPO000101`.
3. The insert into `CASE_DETAILS` fails.
4. Spring rolls back A's transaction.
5. The counter update is rolled back too, so the value returns to 100.
6. B, who was waiting, can now increment the counter: 100 → 101.
7. B receives `CASEPO000101` and can save the case successfully.

This is safe because A's case was not committed.

**Important:** This is a transactional counter. Its increment is rolled back with the transaction.

An Oracle sequence behaves differently: sequence values are generally not rolled back, so gaps can occur.

## 5. Why SELECT Followed by UPDATE Can Be Unsafe

A risky approach is:

```sql
SELECT LAST_DIGIT
INTO V_LAST_DIGIT
FROM CASE_SEQUENCE_CONFIG
WHERE SEQUENCE_NAME = P_SEQUENCE_NAME;

V_LAST_DIGIT := V_LAST_DIGIT + 1;

UPDATE CASE_SEQUENCE_CONFIG
SET LAST_DIGIT = V_LAST_DIGIT
WHERE SEQUENCE_NAME = P_SEQUENCE_NAME;
```

### Possible Race Condition

1. A reads 100.
2. B reads 100.
3. A calculates 101.
4. B calculates 101.
5. Both try to store 101.

This can lead to both requests attempting to generate the same ID.

The `UPDATE ... RETURNING` approach is safer because the increment is performed atomically by Oracle, and the updated value is returned by that statement.

## 6. The Primary Key Is an Additional Protection

The case table has:

```sql
CASE_ID VARCHAR2(50) PRIMARY KEY
```

A primary key prevents two committed rows from having the same `CASE_ID`.

There are therefore two protections:

- **Row-level locking and atomic update:** Coordinates concurrent counter increments for the same sequence row.
- **Primary key constraint:** Rejects duplicate Case IDs if a collision occurs due to another defect or unexpected path.

The primary key is a final integrity safeguard; it does not replace correct counter logic.

## 7. Why Spring @Transactional Matters

Example service:

```java
@Transactional
public String createCase(String caseType, String customerName) {
    // Call Oracle procedure to generate Case ID

    // Insert case details using the repository

    // Return Case ID
}
```

For the counter increment and case insert to roll back together:

- The procedure call and repository insert must use the same database transaction.
- They must use the same transaction-managed connection and data source.
- The transaction must actually roll back when an error occurs.
- Spring's rollback rules must apply to the exception.

By default, unchecked exceptions trigger rollback, while checked exceptions may need explicit configuration.

If the procedure commits internally, or the insert runs in a separate transaction, the counter increment may not roll back with the case insert.

## 8. Key Takeaways for Revision

- Two users can request Case IDs at the same time.
- Oracle locks the counter row while a transaction updates it.
- A second update to that same row waits until the first transaction finishes.
- `UPDATE ... RETURNING` increments and retrieves the value atomically.
- If the counter update and case insert share one transaction, an insert failure can roll back the counter increment.
- Oracle sequences are not transactional counters; sequence values can be lost on rollback, resulting in gaps.
- The `CASE_DETAILS` primary key prevents duplicate committed Case IDs.
- `@Transactional` is useful only when all relevant database operations participate in the same transaction.

## 9. Quick Interview / Revision Answer

**Q: How does your Oracle procedure handle multiple users generating Case IDs simultaneously?**

The procedure updates the relevant row in `CASE_SEQUENCE_CONFIG` using `UPDATE ... RETURNING`. Oracle performs the increment atomically and locks that row for the transaction.

If another user tries to update the same sequence row, their transaction waits until the first transaction commits or rolls back.

This prevents both users from receiving the same counter value.

The generated Case ID is then inserted into `CASE_DETAILS`, whose primary key provides an additional duplicate-prevention safeguard.

With Spring `@Transactional`, the counter update and case insert can roll back together, provided they participate in the same transaction.
