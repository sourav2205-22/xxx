const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function sampleWorkspace(uid, now) {
  return {
    userId: uid,
    name: "Northwind Studio",
    currency: "USD",
    refDate: "2026-12-19",
    businessName: "Northwind Digital Studio LLC",
    contactName: "Morgan Vance",
    senderEmail: "billing@yourstudio.example",
    senderPhone: "+1 (512) 555-0194",
    senderAddress: "410 Market Street, Austin, TX",
    paymentLink: "https://pay.yourstudio.example/invoice",
    wireInstructions: "ACH 021000021",
    defaultTerms: "Net 30",
    annualInterestRate: 12,
    flatLateFee: 35,
    gracePeriodDays: 5,
    autoCalculateFees: true,
    createdAt: now,
    updatedAt: now,
  };
}

function sampleInvoice(uid, wsId, now) {
  return {
    userId: uid,
    workspaceId: wsId,
    invoiceCode: "INV-2026-101",
    clientName: "Harborview Logistics",
    clientEmail: "ap@harborviewlogistics.example",
    contactName: "David Miller",
    issueDate: "2026-09-06",
    dueDate: "2026-10-06",
    amount: 4800,
    status: "Escalated",
    stage: 3,
    notes: "Q3 Freight Dashboard",
    sampleEntry: true,
    followUpLogs: [{ stage: 1, channel: "Email", timestampIso: "2026-10-12T14:20:00Z" }],
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write workspaces or invoices", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauth.collection(`users/${ALICE_UID}/workspaces`).get());
  await assertFails(
    unauth.doc(`users/${ALICE_UID}/workspaces/ws_default`).set(sampleWorkspace(ALICE_UID, now))
  );
  await assertFails(
    unauth.doc(`users/${ALICE_UID}/workspaces/ws_default/invoices/inv_1`).set(sampleInvoice(ALICE_UID, "ws_default", now))
  );
});

test("Owner can create, list, update, and delete workspace with Kotlin-aligned payload", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const wsRef = alice.doc(`users/${ALICE_UID}/workspaces/ws_default`);

  await assertSucceeds(wsRef.set(sampleWorkspace(ALICE_UID, now)));
  await assertSucceeds(alice.collection(`users/${ALICE_UID}/workspaces`).get());
  await assertSucceeds(
    wsRef.update({ name: "Northwind Advisory", updatedAt: new Date(Date.now() - 1000) })
  );

  // Reject ghost field
  await assertFails(wsRef.update({ isAdmin: true, updatedAt: new Date(Date.now() - 1000) }));

  // Reject createdAt mutation
  await assertFails(
    wsRef.update({ createdAt: new Date(Date.now() - 1000), updatedAt: new Date(Date.now() - 1000) })
  );

  // Reject future timestamp
  await assertFails(
    alice.doc(`users/${ALICE_UID}/workspaces/ws_future`).set(sampleWorkspace(ALICE_UID, new Date(Date.now() + 120000)))
  );
});

test("Owner can manage invoices; invalid status/ghost id field/cross-user access are denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/workspaces/ws_1/invoices/inv_1`).set(sampleInvoice(ALICE_UID, "ws_1", now))
  );
  await assertSucceeds(alice.collection(`users/${ALICE_UID}/workspaces/ws_1/invoices`).get());
  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/workspaces/ws_1/invoices/inv_1`).update({
      status: "Paid",
      stage: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid @DocumentId `id` field
  await assertFails(
    alice.doc(`users/${ALICE_UID}/workspaces/ws_1/invoices/inv_2`).set({
      ...sampleInvoice(ALICE_UID, "ws_1", now),
      id: "inv_2",
    })
  );

  // Reject invalid status
  await assertFails(
    alice.doc(`users/${ALICE_UID}/workspaces/ws_1/invoices/inv_1`).update({
      status: "HackStatus",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user isolation
  await assertFails(bob.doc(`users/${ALICE_UID}/workspaces/ws_1/invoices/inv_1`).get());
  await assertFails(bob.collection(`users/${ALICE_UID}/workspaces/ws_1/invoices`).get());
  await assertFails(bob.doc(`users/${ALICE_UID}/workspaces/ws_1/invoices/inv_1`).delete());
});

test("Saved reports and preferences enforce schema bounds and ownership", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/reports/rep_1`).set({
      userId: ALICE_UID,
      workspaceId: "ws_1",
      title: "Board-Ready Executive Report",
      summary: "Portfolio summary verified locally.",
      engineLabel: "Local Verified Math",
      chartType: "donut",
      kpiLabels: ["Outstanding AR", "Overdue"],
      kpiValues: ["$26,330", "$24,380"],
      topInvoiceCodes: ["INV-2026-103", "INV-2026-101"],
      createdAt: now,
    })
  );

  // Reports are immutable (no updates)
  await assertFails(
    alice.doc(`users/${ALICE_UID}/reports/rep_1`).update({ title: "Tampered" })
  );

  // Preferences create + update
  const prefRef = alice.doc(`users/${ALICE_UID}/preferences/settings`);
  await assertSucceeds(
    prefRef.set({
      userId: ALICE_UID,
      themeMode: "dark",
      glassIntensity: "BALANCED",
      languageCode: "en",
      activeWorkspaceId: "ws_1",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    prefRef.update({ themeMode: "light", updatedAt: new Date(Date.now() - 1000) })
  );

  await assertFails(bob.doc(`users/${ALICE_UID}/reports/rep_1`).get());
  await assertFails(bob.doc(`users/${ALICE_UID}/preferences/settings`).get());
});
