# Add Plant Screen — Spec

## Overview
A form screen triggered by tapping the "+" FAB. User fills in plant details and taps Save. After saving, navigates back to the plant list.

---

## Form Fields

| Field | Maps to | UI | Required |
|---|---|---|---|
| Nickname | `userNickname` | OutlinedTextField | No |
| Plant name | `name` | OutlinedTextField | Yes |
| Variety / Scientific name | `scientificName` | OutlinedTextField | No |
| Sow date | `datePlanted` | Read-only field + DatePickerDialog | Yes (defaults to today) |
| Location | `location` | Segmented button: Grow Light / Sunny Window / Shade | Yes |
| Notes | CareLogEntity (see below) | Multi-line OutlinedTextField | No |

**Notes:** `PlantEntity` has no notes column. Non-empty notes are saved as a separate `CareLogEntity` with `action = "note"` after the plant is inserted.

**plantnetId** will be `""` for manual entries — it's only populated by the PlantNet AI identification flow.

---

## Screen Layout (scrollable)

```
┌─────────────────────────────┐
│  ← Add Plant                │  ← Top bar with back button
├─────────────────────────────┤
│                             │
│  Nickname (optional)        │
│  ┌───────────────────────┐  │
│  │                       │  │
│  └───────────────────────┘  │
│                             │
│  Plant name *               │
│  ┌───────────────────────┐  │
│  │                       │  │
│  └───────────────────────┘  │
│                             │
│  Variety / Scientific name  │
│  (optional)                 │
│  ┌───────────────────────┐  │
│  │                       │  │
│  └───────────────────────┘  │
│                             │
│  Sow date *                 │
│  ┌──────────────────── 📅┐  │
│  │ Apr 25, 2026          │  │
│  └───────────────────────┘  │
│                             │
│  Location *                 │
│  [ Grow Light ][ Sunny ]    │
│  [ Shade ]                  │
│                             │
│  Additional notes (optional)│
│  ┌───────────────────────┐  │
│  │                       │  │
│  │                       │  │
│  │                       │  │
│  └───────────────────────┘  │
│                             │
│  ┌───────────────────────┐  │
│  │         Save          │  │
│  └───────────────────────┘  │
│                             │
└─────────────────────────────┘
```

---

## Validation
- Save button is disabled until `name` is non-empty
- All fields trimmed before saving
- Show inline error under Plant name if user tries to submit with it empty

---

## ViewModel (AddPlantViewModel)

Holds all form field state as `MutableStateFlow<String>` (or `LocalDate` for sow date).

Save logic:
1. Build `PlantEntity` with a generated UUID
2. Call `plantDao.insertPlant(plant)`
3. If notes non-empty, call `careLogDao.insertCareLog(...)` with `action = "note"`
4. Emit `SaveState.Success` → triggers `onSaved()` in the composable

Save states: `Idle`, `Saving`, `Success`, `Error(msg)`

Constructor takes `PlantDao` and `CareLogDao`, with a `Factory` companion object (matching existing AppDependencies pattern — no Hilt).

---

## Files

### New
- `ui/screens/AddPlantScreen.kt` — pure content composable, no Scaffold
- `ui/viewmodel/AddPlantViewModel.kt` — form state + save logic

### Modified
- `ui/navigation/Navigation.kt` — add `Routes.ADD_PLANT`, wire `onSaved` to pop back
- `ui/layout/MainLayout.kt` — add `onFabClick: () -> Unit` parameter, connect to FAB

---

## Open Question
Should the Add Plant screen show the full bottom bar + FAB, or just a top bar with a back button? (Lean toward back-button only — it's a focused task.)
