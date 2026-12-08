const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPayload(uid, timestampDate) {
  return {
    userId: uid,
    schemaVersion: 2,
    updatedAtEpochMs: 1733620000000,
    profile: {
      name: "Luna",
      birthDate: "1995-04-12",
      birthTime: "08:30",
      birthplace: "Portland",
      timezone: "America/Los_Angeles",
      sunSign: "Aries",
      moonSign: "Virgo",
      risingSign: "Gemini",
    },
    progress: { Astrology: 2 },
    chartNotes: { "Sun": "Bright curiosity" },
    journalEntries: ["2026-12-07 | Heart | Calm breath"],
    journeyCompleted: { stage_1: true },
    humanDesign: {
      type: "Projector",
      strategy: "Wait for the invitation",
      authority: "Splenic",
      profile: "2/4",
      centers: { Throat: "Defined" },
      gates: "1, 8",
      channels: "1-8",
      notes: "Observant",
    },
    frequencyLab: { hz: 432.0, reflection: "Warm tone" },
    lunarCalendar: { date: "2026-12-07", reflection: "Waxing reflection" },
    dailyDashboard: { date: "2026-12-07", completed: true, reflection: "Checked in" },
    chakraStudio: { selected: 3, sessions: 2, minutes: 6, reflection: "Heart ease" },
    sacredGeometry: { selected: 1, reflection: "Seed symmetry" },
    createdAt: timestampDate,
    updatedAt: timestampDate,
  };
}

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read, list, or write user state", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validPayload(ALICE_UID, new Date(Date.now() - 1000)))
  );
});

test("Authenticated owner can create and partially update own state, rejecting immutable or ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validPayload(ALICE_UID, created))
  );

  // Valid partial update preserving createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      frequencyLab: { hz: 528.0, reflection: "Updated listening note" },
      updatedAtEpochMs: 1733620005000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field on create
  const ghost = validPayload(ALICE_UID, created);
  ghost.isAdmin = true;
  await assertFails(aliceDb.collection("users").doc("alice_ghost").set(ghost));

  // Reject invalid out-of-range frequency
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      frequencyLab: { hz: 5000.0, reflection: "Too high" },
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated user cannot read, list, update, or delete another user's document", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validPayload(BOB_UID, new Date(Date.now() - 10000)));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      updatedAtEpochMs: 1733620009000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());
});
