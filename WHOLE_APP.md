# PocketFlow: The Definitive Application Blueprint (WHOLE_APP)

This document serves as the single source of truth for the PocketFlow Android S23 project. It consolidates the original iOS logic audit, the Android transition requirements, and the final architectural decisions.

---

## 1. Project Overview & Vision
PocketFlow is a minimalist personal expense tracker and bill-splitting tool. The goal is a **1:1 Native Android Port** for the Samsung Galaxy S23 that replicates the premium, high-animation feel of SwiftUI while leveraging hardware-level Android functionality.

### Core Philosophy
- **Zero Assumption**: All logic mirrors the original Swift implementation unless explicitly improved.
- **Premium Aesthetics**: Heavy typography, hidden action bars, and bouncy spring transitions.
- **Hardware Integration**: Notch overlays, back-tap triggers, and Glance widgets.

---

## 2. Technical Stack
- **Language**: Kotlin 2.0+
- **UI**: Jetpack Compose (Material 3 overrides)
- **Data**: Room Persistence (SQL)
- **Math**: `java.math.BigDecimal` (Banker's Rounding: `HALF_EVEN`)
- **Animations**: `Compose Spring` (0.4 response / 0.8 damping parity)
- **Hardware**: DisplayCutout API, System Alert Window, Samsung RegiStar Intent.

---

## 3. Data Architecture (The Room Schema)
Unlike the volatile iOS prototype, the Android version is entirely persistent.

### Entities
| Entity | Responsibility |
| :--- | :--- |
| **UserEntity** | The primary profile. Replaces the mathematical "+1" shortcut by being an explicit split participant. |
| **TransactionEntity** | Core ledger. Fields: `id`, `category`, `amount (BigDecimal)`, `date`, `isCredit`, `note`. |
| **FriendEntity** | Registry for debt tracking. Linked to Android `ContactsContract`. |
| **FriendTransaction** | Relational mapping for specific items a friend owes or has paid back. |

### Data Strategy
- **Volatile-Free**: No memory-only stores. Every transaction is committed directly to SQLite internal storage.
- **Reactive Flow**: The `TransactionDao` emits a `Flow<BigDecimal>` for the total balance, which the home screen and widgets both observe.

---

## 4. Business Logic & Constraints

### The "Contri" Engine
1. **Total Split**: `Total Amount / (Active Friends + UserEntity)`.
2. **Locked Sums**: If a user manually edits a friend's split, that amount is "Locked."
3. **Distribution**: `Remaining Balance / Number of Unlocked Participants`.
4. **Precision**: All math uses `BigDecimal`. $100 / 3$ will be handled via Banker's Rounding to ensure currency integrity.

### The "Read-Only" Guard (New)
- **7-Day Edit Window**: To ensure ledger integrity, transactions become immutable **7 days after their creation date**.
- **UI Logic**: After 7 days, the `HistoryView` disables click-to-edit interactions, or the `EditTransactionSheet` disables all text fields and the "Save" button.

---

## 5. UI/UX & Interactions

### The Three Pillars (Tabs)
1. **Home (Logging)**:
   - "Available Balance" displays in a large, blue-tinted capsule.
   - Entry field triggers an "Expanding Card" animation using `AnimateContentSize`.
2. **History (Ledger)**:
   - Inset-grouped list showing icon, amount, and category.
   - Shows "Pending" tags for transactions missing descriptions.
3. **Dashboard (Analytics)**:
   - **Interactive Donut Chart**: Tapping a slice pops it out (radii expansion) and dims neighbors.
   - A circular "Deadzone" in the center prevents accidental clicks on the center text.

### Hardware Overlays
- **Quick-Log Notch**: A pill-shaped UI drops from the S23 camera punch-hole when triggered by a double back-tap.
- **Pill Widget**: A Jetpack Glance widget for the home screen showing the real-time balance flux.

---

## 6. Implementation Workflow
1. **Phase 1**: Scaffolding & Theme (Creating `APP_PocketFlow`).
2. **Phase 2**: Data Layer (Room + BigDecimal Converters).
3. **Phase 3**: Logic Layer (Split Engine + 7-Day Restriction).
4. **Phase 4**: UI Components (Expanding Cards & Donut Chart).
5. **Phase 5**: Hardware (Widget & Overlay).

---
*Last Updated: 2026-04-19 | Version 1.0 (Production Blueprint)*
