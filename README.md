# CyberShield – Security Alert Management System
### Java Swing Project | DSA Assignment

---

## How to Compile & Run

```bash
# 1. Make sure Java JDK 11+ is installed
java -version

# 2. Compile all three files together
javac SecurityAlert.java AlertManager.java SecurityAlertSystem.java

# 3. Run
java SecurityAlertSystem
```

---

## File Structure

| File | Purpose |
|------|---------|
| `SecurityAlert.java` | Model class – alertId, alertType, message, severity, timestamp |
| `AlertManager.java`  | Data-structure layer – stores & queries alerts |
| `SecurityAlertSystem.java` | Java Swing GUI – full dark-themed dashboard |

---

## Task Coverage

| Task | Where Implemented |
|------|------------------|
| 1. Extract alertType via `substring()` | `SecurityAlert.extractAlertType()` |
| 2. Class `SecurityAlert` with fields | `SecurityAlert.java` |
| 3. Store alerts in data structure | `AlertManager.java` – `LinkedHashMap` |
| 4. Display critical alerts | Right panel + `AlertManager.getCriticalAlerts()` |
| 5. `StringBuffer` formatting | `SecurityAlert.getFormattedMessage()` |

---

## Data Structure Used

**`LinkedHashMap<String, SecurityAlert>`**

| Property | Benefit |
|----------|---------|
| HashMap behaviour | O(1) average insert / lookup by alertId |
| LinkedList behaviour | Maintains insertion order → chronological display |
| Unique keys | Prevents duplicate alert IDs automatically |

A secondary **`ArrayList<SecurityAlert>`** (criticalAlerts) stores only CRITICAL/HIGH
alerts for fast, dedicated iteration without scanning the full map.

---

## Features

- Add custom alert messages via the input field
- Delete selected alert (row click → Delete button)
- Clear all alerts
- Live stats counter (Total / Critical / High / Medium / Low)
- Color-coded table rows by severity
- Critical alerts panel (right side) updates in real time
- 10 pre-loaded sample alerts on startup
- Status bar with operation feedback
- Dark cybersecurity-themed UI

---

## Further Enhancements (Assignment 2 ideas)

1. **Persistence** – save/load alerts from a JSON or SQLite file
2. **Filtering & search** – filter table by severity or keyword
3. **Export to CSV/PDF** – report generation
4. **Sound alerts** – `Clip` API for audio on CRITICAL severity
5. **Network feed** – socket listener to receive live alerts
6. **Charts** – pie/bar chart of severity distribution using JFreeChart
7. **Login screen** – analyst authentication before viewing alerts
8. **Alert acknowledgement** – mark as reviewed, add analyst notes
