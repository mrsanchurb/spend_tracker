# Expense Logger — Product & Technical Specification (`SPEC.md`)

## 1. Overview & Goals

An offline-first Android expense tracker built with **Kotlin** and **Jetpack Compose** using a **shadcn/ui-inspired Zinc monochrome aesthetic** and native **Compose Canvas** charts.

- **Core workflow:** Log daily spending quickly, inspect monthly totals and category breakdowns, filter transactions, switch months, track an optional monthly budget cap, and export monthly data as CSV.
- **Target platform:** Android (Kotlin, Jetpack Compose, Room with KSP, Material Icons Extended).
- **Privacy & offline stance:** 100% local on-device storage. No accounts, cloud sync, analytics, or network access.

---

## 2. User Flow & Features

1. **Top Bar & Month Navigation**
   - Previous (`<`) and Next (`>`) month controls to view any month's spending.
   - Light / Dark theme toggle (or system default with quick override).
   - **CSV Export** action that writes the active month's expenses to a `.csv` file and opens Android's native share sheet (`Intent.ACTION_SEND`).
2. **Monthly Overview & Interactive Canvas Chart**
   - Displays total monthly spend in bold, tabular currency (`£0.00`).
   - Optional **monthly budget progress bar** drawn with Compose `Canvas` that shifts colour as spending approaches the limit.
   - **Donut chart** drawn with Compose `Canvas` featuring clean gaps between slices and a colour-coded legend showing category totals and percentages.
   - Tapping a slice or legend item toggles a category filter on the transaction list below.
3. **Quick Expense Entry (Modal Bottom Sheet)**
   - Amount input field (decimal entry converted immediately into integer pence/cents).
   - Date selector defaulting to today.
   - Optional short note field plus quick-tap preset chips (e.g., _Coffee_, _Bus Ticket_, _Groceries_).
   - Category **selection chips** (e.g., _Food_, _Groceries_, _Transport_, _Utilities_, _Entertainment_, _Other_).
4. **Transaction History**
   - Chronological list of expenses for the selected month showing category indicator, note, date, and right-aligned tabular amount.
   - Tap to edit an existing expense; swipe to delete with an undo option.

---

## 3. Data Model (Room Database)

Use a single table (`expenses`) with **Room**:

| Field         | Type                                  | Notes                                                                           |
| :------------ | :------------------------------------ | :------------------------------------------------------------------------------ |
| `id`          | `Long`                                | Auto-generated primary key (`@PrimaryKey(autoGenerate = true)`)                 |
| `amountPence` | `Long`                                | Integer pence/cents (`£12.50` -> `1250L`) to avoid floating-point rounding bugs |
| `category`    | `String` (or enum mapped to `String`) | `FOOD`, `GROCERIES`, `TRANSPORT`, `UTILITIES`, `ENTERTAINMENT`, `OTHER`         |
| `timestamp`   | `Long`                                | Epoch milliseconds for clean month filtering and chronological sorting          |
| `note`        | `String`                              | Optional short text description                                                 |

### Required DAO Queries

- Observe expenses within `[startOfMonthMillis, endOfMonthMillis)` ordered by `timestamp` descending.
- Observe or compute category totals (`amountPence` sum per category) for the selected month.
- Insert, update, and delete expense records.

---

## 4. Visual System (shadcn-Inspired Zinc Style)

- **Light Mode:**
  - Background: `#FAFAFA`
  - Surface / Card: `#FFFFFF`
  - Primary Text: `#09090B`
  - Secondary / Muted Text: `#71717A`
  - Border: `#E4E4E7`
- **Dark Mode:**
  - Background: `#09090B`
  - Surface / Card: `#18181B`
  - Primary Text: `#FAFAFA`
  - Secondary / Muted Text: `#A1A1AA`
  - Border: `#27272A`
- **Flat & Crisp Geometry:**
  - Card elevation: `0.dp` shadow/tonal elevation.
  - Hairline borders: `1.dp` (`BorderStroke(1.dp, borderColor)`).
  - Corner radius: `6.dp` to `8.dp` on cards, inputs, buttons, and selection chips.
- **Selection Chips:**
  - Unselected: flat surface with `1.dp` border.
  - Selected: inverted high-contrast fill (`#18181B` with `#FAFAFA` text in light mode; `#FAFAFA` with `#09090B` text in dark mode).
- **Typography:**
  - Use tabular numerals (`fontFeatureSettings = "tnum"`) for all currency totals and amounts.
  - Reserve saturated accent colours strictly for Compose `Canvas` chart slices, category dots, and budget progress indicators.

---

## 5. Technical Guardrails ("Do Not Do")

- **Do not** add `INTERNET` permission, cloud backends, or login flows.
- **Do not** add third-party charting libraries; build charts with Jetpack Compose `Canvas`.
- **Do not** use `Float` or `Double` for money storage or arithmetic; use integer `Long` pence/cents and format for display only.
- **Do not** over-engineer dependency injection; keep wiring simple via manual container/ViewModel factory in `MainActivity`.
