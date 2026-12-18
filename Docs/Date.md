[//]: # (# Java Date, Milliseconds, UTC, IST and JWT Expiration – Revision Notes)

[//]: # ()
[//]: # (## 1. How does Java store Date?)

[//]: # ()
[//]: # (Java's `java.util.Date` internally represents a specific point in time as milliseconds since the Unix Epoch.)

[//]: # ()
[//]: # (**Unix Epoch:**)

[//]: # (- Starting date: January 1, 1970)

[//]: # (- Starting time: 00:00:00 UTC)

[//]: # ()
[//]: # (Example:)

[//]: # ()
[//]: # (```java)

[//]: # (Date date = new Date&#40;&#41;;)

[//]: # ()
[//]: # (System.out.println&#40;date.getTime&#40;&#41;&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (Output &#40;illustrative&#41;:)

[//]: # ()
[//]: # (```text)

[//]: # (1795165997615)

[//]: # (```)

[//]: # ()
[//]: # (This number represents milliseconds elapsed since January 1, 1970.)

[//]: # ()
[//]: # (**Important:** Java does not internally store month names, years, or timezone names in a `Date` object.)

[//]: # ()
[//]: # (### Comment for future reference)

[//]: # ()
[//]: # (```java)

[//]: # (// Date internally stores time as milliseconds since the Unix Epoch)

[//]: # (// &#40;January 1, 1970, UTC&#41;. When printed, Java converts those milliseconds)

[//]: # (// into a human-readable date and time using the JVM's default timezone.)

[//]: # (// The timezone itself is not stored in Date.)

[//]: # (```)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 2. Why does Date print month, year and IST?)

[//]: # ()
[//]: # (Consider:)

[//]: # ()
[//]: # (```java)

[//]: # (Date expiryDate = jwtService.extractExpiration&#40;token&#41;;)

[//]: # ()
[//]: # (System.out.println&#40;expiryDate&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (Output:)

[//]: # ()
[//]: # (```text)

[//]: # (Sat Nov 21 14:43:17 IST 2026)

[//]: # (```)

[//]: # ()
[//]: # (Why?)

[//]: # ()
[//]: # (Because Java's `Date.toString&#40;&#41;` converts the internally stored milliseconds into a human-readable format.)

[//]: # ()
[//]: # (The JVM uses its default timezone while displaying the date.)

[//]: # ()
[//]: # (For example, the same timestamp can be displayed as:)

[//]: # ()
[//]: # (- India: IST)

[//]: # (- London: GMT &#40;depending on the date&#41;)

[//]: # (- USA: Local timezone)

[//]: # ()
[//]: # (The actual timestamp remains the same.)

[//]: # ()
[//]: # (**Remember:** IST is used for displaying the date, not for storing the timestamp.)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 3. What is UTC?)

[//]: # ()
[//]: # (UTC stands for Coordinated Universal Time.)

[//]: # ()
[//]: # (It is the global reference time used to calculate time across different countries.)

[//]: # ()
[//]: # (India follows IST &#40;Indian Standard Time&#41;.)

[//]: # ()
[//]: # (```text)

[//]: # (IST = UTC + 05:30)

[//]: # (```)

[//]: # ()
[//]: # (Example:)

[//]: # ()
[//]: # (| Timezone | Time |)

[//]: # (|---|---|)

[//]: # (| UTC | 10:00 AM |)

[//]: # (| India &#40;IST&#41; | 03:30 PM |)

[//]: # ()
[//]: # (Both represent the exact same moment.)

[//]: # ()
[//]: # (**Important:** `System.currentTimeMillis&#40;&#41;` does not depend on India's timezone or any other timezone.)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 4. What does System.currentTimeMillis&#40;&#41; return?)

[//]: # ()
[//]: # (```java)

[//]: # (long currentTime = System.currentTimeMillis&#40;&#41;;)

[//]: # ()
[//]: # (System.out.println&#40;currentTime&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (It returns the current timestamp in milliseconds since January 1, 1970, 00:00:00 UTC.)

[//]: # ()
[//]: # (Important points:)

[//]: # ()
[//]: # (- Returns a `long`.)

[//]: # (- Represents the current point in time.)

[//]: # (- Does not return IST or UTC formatted text.)

[//]: # (- Is independent of the server's timezone.)

[//]: # ()
[//]: # (### Difference between Date.getTime&#40;&#41; and System.currentTimeMillis&#40;&#41;)

[//]: # ()
[//]: # (| Method | Meaning |)

[//]: # (|---|---|)

[//]: # (| `Date.getTime&#40;&#41;` | Returns the Date object's timestamp in milliseconds |)

[//]: # (| `System.currentTimeMillis&#40;&#41;` | Returns the current timestamp in milliseconds |)

[//]: # ()
[//]: # (Both use the same starting point and unit.)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 5. Can we directly compare milliseconds?)

[//]: # ()
[//]: # (**Yes! Absolutely.**)

[//]: # ()
[//]: # (Since both values represent milliseconds from the same starting point, we can compare them directly.)

[//]: # ()
[//]: # (Example:)

[//]: # ()
[//]: # (```java)

[//]: # (Date expiryDate = jwtService.extractExpiration&#40;token&#41;;)

[//]: # ()
[//]: # (long expiryMillis = expiryDate.getTime&#40;&#41;;)

[//]: # (long currentMillis = System.currentTimeMillis&#40;&#41;;)

[//]: # ()
[//]: # (if &#40;expiryMillis <= currentMillis&#41; {)

[//]: # (    System.out.println&#40;"Token expired"&#41;;)

[//]: # (} else {)

[//]: # (    System.out.println&#40;"Token is still valid"&#41;;)

[//]: # (})

[//]: # (```)

[//]: # ()
[//]: # (### Why does this work?)

[//]: # ()
[//]: # (Suppose:)

[//]: # ()
[//]: # (```text)

[//]: # (Expiry timestamp: 1795271597000)

[//]: # (Current timestamp: 1795165997000)

[//]: # (```)

[//]: # ()
[//]: # (Since the expiry timestamp is greater than the current timestamp, the token is still valid.)

[//]: # ()
[//]: # (We don't need timezone conversion to compare these values.)

[//]: # ()
[//]: # (**Remember:** Comparing timestamps does not require converting them into human-readable date formats.)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 6. Why can't we directly convert Date into LocalDateTime?)

[//]: # ()
[//]: # (This is an important Java concept.)

[//]: # ()
[//]: # (They represent time differently.)

[//]: # ()
[//]: # (### Date)

[//]: # ()
[//]: # (`java.util.Date` represents an exact point in time using milliseconds since the Unix Epoch.)

[//]: # ()
[//]: # (### LocalDateTime)

[//]: # ()
[//]: # (`LocalDateTime` represents a date and time without timezone information.)

[//]: # ()
[//]: # (Example:)

[//]: # ()
[//]: # (```java)

[//]: # (LocalDateTime dateTime =)

[//]: # (    LocalDateTime.of&#40;2026, 11, 21, 14, 43, 17&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (But is this 2:43 PM in India or London?)

[//]: # ()
[//]: # (Java cannot determine that because `LocalDateTime` does not contain timezone information.)

[//]: # ()
[//]: # (Therefore, Java needs a timezone when converting an exact timestamp into a local date and time.)

[//]: # ()
[//]: # (Java does not provide a direct `Date.toLocalDateTime&#40;&#41;` method.)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 7. Why do we use Instant in between?)

[//]: # ()
[//]: # (The conversion process is:)

[//]: # ()
[//]: # (```text)

[//]: # (Date)

[//]: # (  |)

[//]: # (  v)

[//]: # (Instant)

[//]: # (  |)

[//]: # (  v)

[//]: # (ZonedDateTime)

[//]: # (  |)

[//]: # (  v)

[//]: # (LocalDateTime)

[//]: # (```)

[//]: # ()
[//]: # (Each step has a purpose.)

[//]: # ()
[//]: # (### Step 1: Date to Instant)

[//]: # ()
[//]: # (```java)

[//]: # (date.toInstant&#40;&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (Converts the old `Date` API into the modern Java Time API.)

[//]: # ()
[//]: # (`Instant` represents an exact point in time on the UTC timeline.)

[//]: # ()
[//]: # (### Step 2: Instant to ZonedDateTime)

[//]: # ()
[//]: # (```java)

[//]: # (.atZone&#40;ZoneId.systemDefault&#40;&#41;&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (Applies the server's default timezone.)

[//]: # ()
[//]: # (For example, if the server timezone is `Asia/Kolkata`, it applies IST &#40;UTC +05:30&#41;.)

[//]: # ()
[//]: # (### Step 3: ZonedDateTime to LocalDateTime)

[//]: # ()
[//]: # (```java)

[//]: # (.toLocalDateTime&#40;&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (Extracts the local date and time while removing timezone information.)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 8. Our JWT expiration conversion code)

[//]: # ()
[//]: # (We are currently using:)

[//]: # ()
[//]: # (```java)

[//]: # (LocalDateTime expiryDate = jwtService.extractExpiration&#40;token&#41;)

[//]: # (        .toInstant&#40;&#41;)

[//]: # (        .atZone&#40;ZoneId.systemDefault&#40;&#41;&#41;)

[//]: # (        .toLocalDateTime&#40;&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (### Explanation with comments)

[//]: # ()
[//]: # (```java)

[//]: # (/*)

[//]: # ( * Extract the JWT expiration date and convert it into LocalDateTime.)

[//]: # ( *)

[//]: # ( * 1. extractExpiration&#40;token&#41;)

[//]: # ( *    - Returns java.util.Date containing the JWT expiration timestamp.)

[//]: # ( *)

[//]: # ( * 2. toInstant&#40;&#41;)

[//]: # ( *    - Converts Date into Instant, representing an exact point in time)

[//]: # ( *      independent of any timezone &#40;UTC-based&#41;.)

[//]: # ( *)

[//]: # ( * 3. atZone&#40;ZoneId.systemDefault&#40;&#41;&#41;)

[//]: # ( *    - Converts Instant into ZonedDateTime using the server's default timezone.)

[//]: # ( *    - For example, Asia/Kolkata uses IST &#40;UTC +05:30&#41;.)

[//]: # ( *)

[//]: # ( * 4. toLocalDateTime&#40;&#41;)

[//]: # ( *    - Extracts the date and time without timezone information.)

[//]: # ( *    - Useful when the entity/database field is LocalDateTime.)

[//]: # ( *)

[//]: # ( * Note:)

[//]: # ( * - LocalDateTime does not store timezone or UTC offset information.)

[//]: # ( * - Ensure consistent timezone handling between the application and database.)

[//]: # ( * - For applications requiring timezone-independent timestamps,)

[//]: # ( *   consider using Instant instead.)

[//]: # ( */)

[//]: # (LocalDateTime expiryDate = jwtService.extractExpiration&#40;token&#41;)

[//]: # (        .toInstant&#40;&#41;)

[//]: # (        .atZone&#40;ZoneId.systemDefault&#40;&#41;&#41;)

[//]: # (        .toLocalDateTime&#40;&#41;;)

[//]: # (```)

[//]: # ()
[//]: # (### Why are we doing this in our project?)

[//]: # ()
[//]: # (Our entity currently uses:)

[//]: # ()
[//]: # (```java)

[//]: # (private LocalDateTime expiryDate;)

[//]: # (```)

[//]: # ()
[//]: # (Therefore, we convert the JWT expiration `Date` into `LocalDateTime` before saving it.)

[//]: # ()
[//]: # (The conversion is for storing the value in the chosen Java type, not because JWT expiration comparison requires it.)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 9. Quick revision table)

[//]: # ()
[//]: # (| Java API | What it represents | Timezone information |)

[//]: # (|---|---|---|)

[//]: # (| `Date` | Exact timestamp in milliseconds | Not stored |)

[//]: # (| `Instant` | Exact point in time | UTC timeline |)

[//]: # (| `ZonedDateTime` | Date and time with timezone | Yes |)

[//]: # (| `LocalDateTime` | Date and time without timezone | No |)

[//]: # (| `System.currentTimeMillis&#40;&#41;` | Current timestamp in milliseconds | Timezone independent |)

[//]: # ()
[//]: # (---)

[//]: # ()
[//]: # (## 10. Final takeaways)

[//]: # ()
[//]: # (1. `Date` internally represents time using milliseconds.)

[//]: # (2. `Date.toString&#40;&#41;` displays a readable date using the JVM's default timezone.)

[//]: # (3. UTC is the global reference time.)

[//]: # (4. India follows IST, which is UTC +05:30.)

[//]: # (5. `System.currentTimeMillis&#40;&#41;` is independent of India's timezone.)

[//]: # (6. `Date.getTime&#40;&#41;` and `System.currentTimeMillis&#40;&#41;` can be compared directly.)

[//]: # (7. Java does not provide a direct `Date` to `LocalDateTime` conversion.)

[//]: # (8. We use `Instant` in between to represent the exact point in time before applying a timezone.)

[//]: # (9. `LocalDateTime` does not contain timezone information.)

[//]: # (10. Timezone conversion is not required merely to compare JWT expiration timestamps.)

[//]: # ()
[//]: # (**Most important concept to remember:**)

[//]: # ()
[//]: # (> A timestamp represents an exact moment in time. A timezone determines how that moment is displayed as a local date and time.)

[//]: # ()
[//]: # (For our JWT revocation implementation, we can continue using `LocalDateTime` for database storage while understanding that direct millisecond comparison is also possible for expiration checks.)
