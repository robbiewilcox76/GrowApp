# Plant Detail Screen — Spec

## Layout (scrollable)

```
┌─────────────────────────────────┐
│ ←  Robbie               [⋮ menu]│  TopBar: back + overflow (Edit, Delete)
├─────────────────────────────────┤
│  [●photo●]  Robbie              │  Hero row
│             Early Prince Cucumber│
│             📍 Grow Light       │
│             🌱 Sown: Apr 1, 2026 │
├─────────────────────────────────┤
│ ← [img1] [img2] [img3] [+] →   │  Horizontal photo gallery
├─────────────────────────────────┤
│ 🤖 Claude Insights    [Refresh] │  Claude section header
│ ─────────────────────────────── │
│ 💧 Water every 3 days           │  Watering rec
│ ☀️  Bright indirect light       │  Light rec
│                                 │
│ "Your plant looks healthy and   │  General feedback
│  well-established. The leaves   │
│  show good colour..."           │
├─────────────────────────────────┤
│ [ Log Care ]  [ 📷 New Photo ]  │  Action buttons
├─────────────────────────────────┤
│ Care History                    │
│ ● Apr 25 · Watered              │
│ ● Apr 23 · Note: "repotted..."  │
│ ● Apr 20 · Light check          │
└─────────────────────────────────┘
```

---

## Sections

### Hero Row
- Circular photo (100dp), falls back to plant.png placeholder
- **Name**: `userNickname ?: name`
- **Species**: `scientificName` (omitted if empty)
- **Location**: formatted from enum ("grow_light" → "Grow Light")
- **Sow date**: formatted Long timestamp

### Photo Gallery
- Horizontal `LazyRow` of all photos for this plant (from `PhotoDao.getPhotosForPlant()`)
- Each photo is a tappable thumbnail (full-screen view is out of scope for now)
- A "+" tile at the end navigates to `ADD_PLANT_CAMERA` and saves the returned photo

### Claude Insights
- Card with three sub-sections: **Watering**, **Light**, **General feedback**
- **First time**: generated automatically in the background when the plant is first created (triggered from `AddPlantViewModel.save()`)
- **Subsequent views**: shown from stored value; manual **Refresh** button re-triggers the API call
- Shows a loading shimmer while generating, error state with retry if it fails
- **Stored in DB**: new `ClaudeInsightEntity` table (plantId, watering, light, feedback, generatedAt)

### Actions
- **Log Care** button — opens a bottom sheet with care type picker (Watered, Light Check, Health Check, Note) + optional text field
- **New Photo** button — navigates to `ADD_PLANT_CAMERA`, saves returned photo, optionally re-triggers Claude

### Care History
- `LazyColumn` of `CareLogEntity` entries for this plant, newest first
- Each row: icon for action type + timestamp + notes if present
- Empty state: "No care events yet"

---

## Claude API Input

Sent to `ClaudeVisionService` (already in the app):

| Input | Notes |
|---|---|
| Plant info | Name, variety, location, sow date |
| Latest photo | Base64-encoded via `FileUtil.fileToBase64()` — used for visual assessment |
| Care log history | Last 10 entries |
| Weather | Placeholder for now — all current locations are indoor. Outdoor support requires adding location type + Open-Meteo call, deferred. |
| User notes | Optional context the user adds at refresh time (text field in a dialog before triggering) |

Claude output schema (JSON):
```json
{
  "watering": "Water every 3 days, soil should dry slightly between waterings",
  "light": "Bright indirect light, 6+ hours per day",
  "feedback": "Your plant looks healthy and well-established..."
}
```

---

## Data Requirements

### New: `ClaudeInsightEntity`
```
id, plantId (FK), watering (text), light (text), feedback (text), generatedAt (Long)
```
Needs to be added to `PlantDatabase` entities list and bumped to version 3.

### Existing DAOs used
- `PhotoDao.getPhotosForPlant(plantId)` — photo gallery
- `CareLogDao.getCareLogsForPlant(plantId)` — care history
- New `ClaudeInsightDao` — insert + getLatestForPlant

---

## Navigation

- Entry point: tapping a `PlantProfileTile` on the list screen → `navController.navigate("plant_detail/{plantId}")`
- `PlantListScreen.onPlantClick` currently navigates to `Routes.CAMERA` — needs to change to `Routes.PLANT_DETAIL`
- Back: `navController.popBackStack()`
- Photo gallery "+" tap: navigates to `ADD_PLANT_CAMERA`, returns URI via `savedStateHandle`

---

## Files to Create
- `ui/screens/PlantDetailScreen.kt` — pure content composable
- `ui/viewmodel/PlantDetailViewModel.kt` — fetches plant, photos, care logs, Claude insight
- `data/local/entities/ClaudeInsightEntity.kt`
- `data/local/dao/ClaudeInsightDao.kt`

## Files to Modify
- `data/local/PlantDatabase.kt` — add `ClaudeInsightEntity`, version → 3
- `ui/navigation/Navigation.kt` — add `Routes.PLANT_DETAIL`, update `onPlantClick`
- `ui/screens/PlantListScreen.kt` — `onPlantClick` passes plantId
- `services/AddPlantViewModel.kt` — trigger Claude insight generation after save

---

## Decisions
- **Log Care** — modal bottom sheet
- **Edit and Delete** — out of scope for now, overflow menu omitted

---

## Build Order

- [ ] **1. Database — Claude Insights**
  - Create `ClaudeInsightEntity` (plantId, watering, light, feedback, generatedAt)
  - Create `ClaudeInsightDao` (insert, getLatestForPlant)
  - Add to `PlantDatabase`, bump version to 3

- [ ] **2. PlantDetailViewModel**
  - Fetch `PlantEntity` by ID
  - Fetch `PhotoEntity` list (gallery)
  - Fetch `CareLogEntity` list (history)
  - Fetch latest `ClaudeInsightEntity`
  - Handle Claude insight generation (trigger + store result)
  - Handle new photo saved (from camera)

- [ ] **3. PlantDetailScreen — Hero + Info**
  - Circular photo, name, species, location, sow date

- [ ] **4. PlantDetailScreen — Photo Gallery**
  - Horizontal `LazyRow` of photos + "+" tile that navigates to camera

- [ ] **5. PlantDetailScreen — Claude Insights Card**
  - Watering rec, light rec, general feedback
  - Loading/error states, Refresh button

- [ ] **6. PlantDetailScreen — Log Care Bottom Sheet**
  - Care type picker (Watered, Light Check, Health Check, Note)
  - Optional notes field, submit saves to DB

- [ ] **7. PlantDetailScreen — Care History Feed**
  - Chronological list of `CareLogEntity` entries with icons

- [ ] **8. Navigation wiring**
  - Add `Routes.PLANT_DETAIL`, pass plantId as nav argument
  - Update `onPlantClick` in PlantListScreen

- [ ] **9. Trigger Claude from AddPlantViewModel**
  - After save completes, kick off Claude insight generation in the background
