# How Flyway Works

> Flyway moves your database schema from one state to another through ordered migrations, and remembers what has already been applied.

---

##  Core Concepts

| # | Concept | Description |
|---|---------|-------------|
| 1 | **Migration scripts** | Ordered scripts that move the database schema from one state to another — similar to commits in Git |
| 2 | **Schema history / version table** | Tools track which migrations have already been applied inside the database (Flyway uses a schema history table) so completed scripts are not re-run unnecessarily |

---

##  How Things Are Saved in `flyway_schema_history`

When Flyway runs against a database for the first time, it checks if `flyway_schema_history` exists and creates it automatically if needed.

For each migration or baseline action, Flyway saves metadata fields such as:

- `version`
- `installed_rank`
- `description`
- `script`
- *etc.*

---

##  Execution & Validation Flow

### 1 Scan & Compare
Flyway scans your configured migration locations (such as `db/migration` or classpath resources) and reads existing rows from `flyway_schema_history`.

### 2 Validate Checksums
For versioned migrations already recorded as applied, Flyway compares the stored checksum against the current file on disk.

> **Warning:** Editing a versioned migration after it has run causes a checksum mismatch error unless repaired or addressed properly.

### 3 Select Pending Migrations
- **Versioned migrations** (`V...`) run once in numerical/version order
- **Repeatable migrations** (`R...`) run after versioned ones whenever their content/checksum changes

### 4 Record Outcome
Flyway executes pending scripts and writes their status, timing, and checksum into `flyway_schema_history`.

---

## 🛠️ Flyway Commands

Commands for inspecting, checking, and managing your database migration state **without manually editing** `flyway_schema_history`.

Depending on how you run Flyway, you invoke them via:

| Tool | Example |
|------|---------|
| CLI | `flyway info` |
| Maven | `mvn flyway:info` |

---

##  The Four Commands Explained

### `info`
```bash
flyway info
```
Prints a table showing every migration (applied, pending, out-of-order, or failed) along with its version, description, state, and execution timestamp.

 **Use it as:** a read-only status check before deploying or debugging.

---

###  `validate`
```bash
flyway validate
```
Checks that migrations already applied to the database still match the migration scripts on disk (such as verifying file checksums haven't changed and expected migrations aren't missing).

🔒 It does **not** modify the database — it fails if drift or tampering is detected.

---

###  `repair`
```bash
flyway repair
```
Fixes metadata mismatches in `flyway_schema_history` when something goes out of sync.

**Common uses:**
- Removing failed migration entries (after fixing the underlying issue)
- Updating stored checksums when a previously applied script was intentionally corrected

---

###  `baseline`
```bash
flyway baseline
```
Initializes `flyway_schema_history` on a database that already has tables/objects created outside Flyway. It inserts a baseline record at a chosen version (defaulting to `1`) so Flyway treats existing schema objects as already present and only runs newer migrations (`V2`, `V3`, etc.).

---

## 📌 Quick Reference

| Command |    Modifies DB?     | Purpose |
|---------|:-------------------:|---------|
| `info` |         NO          | Show migration status |
| `validate` |         NO          | Detect drift / checksum mismatches |
| `repair` | YES (history table) | Fix metadata mismatches |
| `baseline` | YES (history table) | Start Flyway on an existing database |