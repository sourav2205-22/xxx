# ClearAR — Narrated Tutorial Video Script & Storyboard

**Target Length:** ~4 minutes 30 seconds  
**Format:** 1080×2400 (vertical phone) or 1920×1080 (Streaming Emulator framed beside captions)  
**Voice Style:** Calm, executive, private-banking advisor tone (135–145 words/minute)  
**Recommended Recording Setup:** Open ClearAR in the AI Studio Streaming Emulator or on an Android device, sign in with a dedicated Google test account (for example, a workspace QA Gmail account), and capture screen + microphone (or generate narration from the Voiceover blocks below using any TTS studio).

---

## Scene 1 — Welcome & Google Sign-In (0:00 – 0:35)

**On-Screen Action**
- Launch **ClearAR** on the Android home screen (highlight the custom emerald & champagne monogram icon).
- Pause on the **Obsidian Liquid Glass** sign-in screen showing the drifting ambient light orbs and **Sign in with Google** button.
- Tap **Sign in with Google**, select your test Google account, and wait for the app to load the seeded workspace.

**Voiceover**
> "Welcome to ClearAR — your private-banking command center for accounts receivable recovery. Every invoice, workspace preference, follow-up audit log, and saved executive report syncs in real time through Firebase Firestore, secured behind Google Sign-In. Tap Sign in with Google to enter your isolated cloud workspace. On your very first launch, ClearAR automatically seeds a realistic nine-invoice portfolio so you can explore every feature immediately."

---

## Scene 2 — Ledger, KPI Grid & Interactive Aging Bar (0:35 – 1:25)

**On-Screen Action**
- Highlight the top **Workspace Switcher**, **LIVE** cloud sync badge, and sample-data banner.
- Scroll slowly over the 6-tile **KPI grid** (Outstanding AR, Overdue Exposure, Accrued Late Fees, Weighted DSO, Projected Recovery, Collected).
- Tap the **90+ Days** aging bucket chip to filter the ledger down to the most urgent accounts, then tap again to clear the filter.
- Type `Redbridge` into the search box, switch the **Sort** order to *Days Overdue*, and clear the search.

**Voiceover**
> "You land directly on the Ledger. At the top, you see your active workspace and live cloud sync indicator. Below that, six real-time KPI cards track your total outstanding receivables, overdue exposure, statutory late fees, weighted Days Sales Outstanding, projected recovery, and collected cash. Tap any segment in the interactive aging bar — like ninety-plus days — to instantly filter delinquent accounts. Use the search bar, status chips, and priority sorting to surface the invoices putting the most working capital at risk."

---

## Scene 3 — Adding Invoices & CSV Import/Export (1:25 – 2:00)

**On-Screen Action**
- Tap **Add Invoice**, enter `INV-2026-201`, client `Summit Advisory`, amount `3500`, due date `2026-10-15`, and tap **Save**.
- Point out the KPI grid updating instantaneously.
- Tap **Import CSV**, paste a sample multi-row CSV with a quoted company name (e.g. `"Acme, Corp"`), and tap **Import**.
- Tap **Export CSV** to show spreadsheet-safe RFC-4180 export (formula-injection protected).
- Optionally tap **Clear Sample Data** banner when moving from testing to real billing.

**Voiceover**
> "Adding an invoice takes seconds — tap Add, fill in the invoice code, client, amount, and due date, and hit Save. Your KPIs, late fees, and priority scores recalculate immediately and sync to the cloud. Moving over from a spreadsheet? Tap Import CSV to batch-upload invoices in one tap, including quoted client names and formatted currency values. Export CSV produces a clean, formula-safe file ready for Excel, Google Sheets, or your accountant."

---

## Scene 4 — 5-Stage Escalation Studio (2:00 – 2:45)

**On-Screen Action**
- From the Ledger, tap **Escalate** on `INV-2026-103` (*Redbridge Architecture*).
- ClearAR jumps straight into the **Studio** tab with that account selected.
- Tap through stages **1 (Friendly Check-in)** → **3 (Late Fee Notice)** → **5 (Final Formal Demand)**.
- Toggle the tone switcher: **Diplomatic** → **Direct** → **Firm** to show instant copy rewriting.
- Switch across the **Email**, **SMS**, **Call**, and **Audit** sub-tabs.
- Tap **Log Follow-Up** and show the timestamped entry appearing inside the Audit log.

**Voiceover**
> "When it is time to collect, tap Escalate on any invoice to jump straight into the five-stage Escalation Studio. Choose from a Friendly Check-in at Stage one, a Late Fee Notice at Stage three that itemizes APR interest and flat admin fees, all the way to a Final Formal Demand at Stage five. Switch between Diplomatic, Direct, and Firm tones depending on the client relationship. Every account also includes ready-to-send SMS reminders, structured call scripts, and objection-handling guides. Once you send a notice, tap Log Follow-Up to record a timestamped entry directly into your synced cloud audit trail."

---

## Scene 5 — Multi-Turn Gemini Analyst Chat (2:45 – 3:30)

**On-Screen Action**
- Open the **Analyst** tab and ensure **Chat** is selected.
- Show the **Local Verified** vs **Gemini Chat** toggle. Tap **Local Verified** and tap the quick prompt *Executive AR health summary & aging breakdown* to display instant deterministic math + inline aging bars.
- Switch back to **Gemini Chat**. Tap the persona chips (**Strategist** → **Diplomat** → **Auditor** → **CFO**) and show the model tier chips (**Balanced**, **Deep**, **Interactive**, **Fast**).
- Ask: `"Which two overdue clients should I call first this week?"`, wait for streaming text, then ask a true multi-turn follow-up: `"Draft a softer payment plan option for the first one."`
- Tap **Save** on the response to store it in the **Saved Cloud Reports** library below.

**Voiceover**
> "Next, open the Analyst tab. Local Verified mode runs one hundred percent deterministic math on your ledger with instant aging bars and portfolio donuts — zero network wait. Switch to Gemini Chat for a multi-turn strategist that remembers the conversation. Pick a role persona — Strategist, Diplomat, Auditor, or CFO — and choose your speed tier from Fast to Deep reasoning. Ask which accounts to prioritize, then follow up naturally to refine payment plans or waiver offers. Tap Save on any analysis to sync it permanently to your cloud reports library."

---

## Scene 6 — Score & Decide Triage (3:30 – 4:05)

**On-Screen Action**
- Inside **Analyst**, tap the **Score & Decide** tab.
- Tap **Sort, Score & Decide**. Show the loading indicator, then the ranked invoice decision cards.
- Highlight the **Risk Score (0–100)** badge, **Confidence %**, **Category pill** (e.g., *Legal Review*, *Settlement Offer*), and the calibrated **Escalate Now: YES/NO** and **Waive Fee: YES/NO** checks.
- Filter by **Escalate: Yes**, sort by **Confidence**, then tap **Open Stage 5 in Studio** on the top card.

**Voiceover**
> "Need instant portfolio triage? Switch to Score and Decide. One tap evaluates your open invoices using structured Gemini output, assigning each account a zero-to-one-hundred risk score, confidence percentage, recommended category, and calibrated yes-or-no checks for immediate escalation and late-fee waivers. Filter to Escalate Yes, sort by confidence, and jump straight into the exact recommended stage in Studio."

---

## Scene 7 — Settings, Themes, Languages & Wrap-Up (4:05 – 4:30)

**On-Screen Action**
- Open **Settings**.
- Toggle **Obsidian (Dark)** ↔ **Alabaster (Light)** theme and adjust **Glass Intensity** (*Crisp*, *Balanced*, *Ultra*).
- Show the **7-language selector** (`EN`, `ES`, `FR`, `DE`, `HI`, `AR`, `JA`), **Sender Profile**, **Late-Fee Policy** (APR %, flat fee, grace days), **ROI Calculator**, **Restore Sample Data**, and **Sign Out**.

**Voiceover**
> "Finally, Settings lets you switch between Obsidian dark and Alabaster light Liquid Glass themes, tune frost intensity, choose from seven languages, and configure your sender details and late-fee rules — all synced to your account. Thanks for watching ClearAR. You are ready to recover overdue receivables faster, smarter, and with full clarity."

---

## Recording & QA Checklist
- [ ] Sign in with a real Google test account (Credential Manager requires a Google account; anonymous/email-password auth is disabled by design).
- [ ] Confirm `LIVE` cloud indicator is green before recording Scene 2.
- [ ] Test adding, editing, CSV importing, and deleting a dummy invoice.
- [ ] Test logging a follow-up in Studio and verifying it persists after switching tabs.
- [ ] Test both **Local Verified** and **Gemini Chat** (confirm streaming completes and follow-up references prior turn).
- [ ] Test **Score & Decide** triage and **Open Stage X in Studio** navigation.
- [ ] Reset the workspace to sample data (Settings → **Restore Samples**) before final recording take.
