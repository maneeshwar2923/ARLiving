# PLAN: ARLiving V2 - Girls-Only Pure Veg PG Ecosystem

## Context
ARLiving is transitioning from a basic management app to a premium "Digital Co-Living Ecosystem". The focus is on creating a stunning presentation-ready Android application tailored for a **Girls-Only, Pure Vegetarian PG**. 

We are intentionally **skipping the Admin Dashboard** for this phase to focus entirely on the student-facing (resident) app, demonstrating extreme value to PG owners through operational efficiency and modern aesthetics.

---

## 🚀 Core Pillar: The "Zero Waste" Smart Dining Module
*The ultimate selling point to replace chaotic WhatsApp groups.*

- **Pure Veg Specificity:** The menu UI will be distinctly branded for pure vegetarian cuisine, removing any generic placeholders.
- **Daily Smart Polls:** Students will see a daily poll (e.g., "Dining in for Lunch today?") with a cut-off time.
- **Visual Accountability:** Instead of text, meals will be presented with rich, vibrant imagery or high-end typography using the Elite Premium Dark theme.
- **Food Rating:** A post-meal slider (1-5 stars) to rate the food, keeping cooks accountable.

---

## 🛡️ Core Pillar: Autonomous Security & Operations
*Focusing on safety and peace of mind for residents and their parents.*

- **Dynamic QR Gatepass:** A live-updating QR code on the student's dashboard used for secure entry and exit logging at the PG gate.
- **Late Entry Requests:** A dedicated button to request permission for late college events or work shifts. (Mocked response for presentation).

---

## 💼 Core Pillar: Premium Financials & Helpdesk
*Making rent and complaints feel like a premium service rather than a chore.*

- **UPI Intent / Ledger Payments:** A beautifully designed rent card allowing students to mock-pay via Google Pay/PhonePe and upload a transaction reference.
- **SLA-Driven Complaints:** A chat-style or timeline-style complaint tracker (e.g., "AC Leaking" -> Status: "Plumber Assigned").

---

## 🛠️ Phase 2 Implementation Breakdown

### Phase 2.1: Supabase Architecture 
* **Action:** Update `supabase_setup.sql`.
* **Details:** Add tables for `meal_polls` (tracking yes/no per user per date), `gate_passes` (entry/exit logs), and update `menu` to ensure pure veg structure.

### Phase 2.2: The "Zero Waste" Dining UI
* **Action:** Overhaul `fragment_menu.xml` or create `fragment_dining.xml`.
* **Details:** Implement the daily meal polling UI (Yes/No chips) and the rating slider for yesterday's meal.

### Phase 2.3: Security & Gatepass UI
* **Action:** Update `fragment_dashboard.xml` or create a new tab.
* **Details:** Integrate a QR Code generation library (e.g., ZXing) to display a dynamic student pass.

### Phase 2.4: Kotlin Logic Integration
* **Action:** Create `DiningViewModel.kt` and `SecurityViewModel.kt`.
* **Details:** Tie the new XML UIs to Supabase to save poll responses and fetch gatepass states.

---

## 🤖 Agent Assignments for `/orchestrate`
1. `database-architect`: Will restructure Supabase for Meal Polls and Gatepasses.
2. `frontend-specialist`: Will build the XML layouts for the Polling UI and QR Pass.
3. `backend-specialist`: Will wire the Kotlin ViewModels to the Supabase backend.
4. `test-engineer`: Will ensure the new flows don't break existing navigation.

---

## Verification Criteria
- [ ] Users can submit a "Yes/No" poll for upcoming meals.
- [ ] A dynamic QR code is exclusively generated for the logged-in user.
- [ ] The app maintains strict adherence to the Elite Premium Dark (Onyx/Gold) aesthetic.
- [ ] No admin portal is required; all features are student-facing for the presentation.
