const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pocketpal_123";
const BOB_UID = "bob_pocketpal_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPetPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Mochi",
    species: "DOG",
    speciesPalette: "SAGE_MOSS",
    stage: "BABY",
    xp: 25,
    coins: 60,
    hunger: 85,
    hygiene: 90,
    energy: 80,
    happiness: 95,
    sleeping: false,
    equippedAccessoryId: "",
    unlockedAccessories: [],
    equippedThemeId: "COTTAGE_DAY",
    unlockedThemes: ["COTTAGE_DAY"],
    checkInStreak: 1,
    lastCheckInEpochDay: 20400,
    health: 90,
    education: 50,
    music: 50,
    poopPresent: false,
    poopCreatedAtMillis: 0,
    lastPoopAtMillis: Date.now() - 3000,
    lowHungerSinceMillis: 0,
    sick: false,
    sitterUntilMillis: 0,
    sitterHiresToday: 0,
    sitterHireEpochDay: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validLogPayload(uid, overrides = {}) {
  return {
    userId: uid,
    actionType: "FEED",
    title: "Fed Mochi a Berry Biscuit",
    coinsDelta: 0,
    xpDelta: 12,
    createdAt: new Date(Date.now() - 1000),
    ...overrides,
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

test("Unauthenticated user: cannot read or write pet profiles or logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("pet").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("pet").doc("primary").set(validPetPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("activity_logs").doc("log_1").set(validLogPayload(ALICE_UID))
  );
});

test("Authenticated owner: valid Kotlin pet create, partial update, and query succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const petRef = aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("primary");

  await assertSucceeds(petRef.set(validPetPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("slot_2").set(
      validPetPayload(ALICE_UID, { species: "UNICORN", name: "Pip" })
    )
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("slot_3").set(
      validPetPayload(ALICE_UID, { species: "FROG", name: "Pebble" })
    )
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("pet").get());
  await assertSucceeds(petRef.get());

  await assertSucceeds(
    petRef.update({
      hunger: 100,
      health: 96,
      education: 70,
      music: 65,
      poopPresent: true,
      poopCreatedAtMillis: Date.now() - 1000,
      sick: true,
      xp: 37,
      coins: 65,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Shadow update, immutable field tampering, @DocumentId id injection, and invalid stat bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const petRef = aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("primary");
  await assertSucceeds(petRef.set(validPetPayload(ALICE_UID)));

  // Reject ghost field
  await assertFails(
    petRef.update({
      hunger: 90,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    petRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject stat out of bounds (> 100)
  await assertFails(
    petRef.update({
      hunger: 150,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject negative poopCreatedAtMillis
  await assertFails(
    petRef.update({
      poopCreatedAtMillis: -1,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future timestamp
  await assertFails(
    petRef.update({
      hunger: 80,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid species enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("bad_species").set(
      validPetPayload(ALICE_UID, { species: "DRAGON" })
    )
  );

  // Reject redundant `id` key on create (since Kotlin uses @DocumentId)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("secondary").set(
      validPetPayload(ALICE_UID, { id: "secondary" })
    )
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's pet or logs", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bobDb = ctx.firestore();
    await bobDb.collection("users").doc(BOB_UID).collection("pet").doc("primary").set(validPetPayload(BOB_UID));
    await bobDb.collection("users").doc(BOB_UID).collection("activity_logs").doc("log_1").set(validLogPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("pet").doc("primary").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("pet").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("pet").doc("primary").update({
      coins: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("activity_logs").get());
});

test("Activity logs: owner can create FEED/EDUCATION logs and query, cannot update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const logRef = aliceDb.collection("users").doc(ALICE_UID).collection("activity_logs").doc("log_1");
  const eduRef = aliceDb.collection("users").doc(ALICE_UID).collection("activity_logs").doc("log_2");

  await assertSucceeds(logRef.set(validLogPayload(ALICE_UID)));
  await assertSucceeds(eduRef.set(validLogPayload(ALICE_UID, { actionType: "EDUCATION", title: "Studied pocket lessons" })));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activity_logs").doc("log_sitter")
      .set(validLogPayload(ALICE_UID, { actionType: "SITTER", title: "Hired sitter for Mochi (-40c)", coinsDelta: -40, xpDelta: 0 }))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activity_logs")
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );
  await assertFails(logRef.update({ title: "Tampered log" }));
});

test("Pet sitter fields: valid update succeeds and negative values fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const petRef = aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("primary");
  await assertSucceeds(petRef.set(validPetPayload(ALICE_UID)));

  await assertSucceeds(
    petRef.update({
      coins: 20,
      poopPresent: false,
      poopCreatedAtMillis: 0,
      sitterUntilMillis: Date.now() + 3 * 3600000,
      sitterHiresToday: 1,
      sitterHireEpochDay: 20800,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertFails(
    petRef.update({
      sitterUntilMillis: -1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    petRef.update({
      sitterHiresToday: -1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    petRef.update({
      sitterHireEpochDay: -1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Security settings: owner can save/read PIN hash and delete pet on reset, Bob cannot access Alice's PIN", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const pinRef = aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("security");
  const validPinDoc = {
    userId: ALICE_UID,
    saltHex: "0123456789abcdef0123456789abcdef",
    hashHex: "a".repeat(64),
    updatedAt: new Date(Date.now() - 500),
  };

  await assertSucceeds(pinRef.set(validPinDoc));
  await assertSucceeds(pinRef.get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("security").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("other").set(validPinDoc));
  await assertFails(pinRef.set({ ...validPinDoc, hashHex: "too_short" }));

  const petRef = aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("primary");
  await assertSucceeds(petRef.set(validPetPayload(ALICE_UID)));
  await assertSucceeds(petRef.delete());
});

test("Economy settings: owner can read/write economy doc, new shop items and action types succeed, invalid bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ecoRef = aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("economy");
  const validEco = {
    userId: ALICE_UID,
    adClaimsToday: 2,
    adClaimEpochDay: 20800,
    pendingBonusCoins: 0,
    goalsEpochDay: 20800,
    goalsEpochWeek: 2971,
    dailyGoalsJson: "[]",
    weeklyGoalJson: "",
    albumStagesJson: "{\"CAT\":[\"BABY\"]}",
    albumAccessories: ["flower_bow", "royal_cape"],
    albumThemes: ["COTTAGE_DAY", "LANTERN_GARDEN", "CLOUD_SANCTUARY"],
    retiredPetsJson: "[]",
    updatedAt: new Date(Date.now() - 500),
  };

  await assertSucceeds(ecoRef.set(validEco));
  await assertSucceeds(ecoRef.get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("economy").get());
  await assertFails(ecoRef.set({ ...validEco, adClaimsToday: -1 }));
  await assertFails(ecoRef.set({ ...validEco, extraField: true }));

  const petRef = aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("primary");
  await assertSucceeds(petRef.set(validPetPayload(ALICE_UID, {
    equippedAccessoryId: "royal_cape",
    unlockedAccessories: ["flower_bow", "wizard_hat", "angel_halo", "royal_cape"],
    equippedThemeId: "CLOUD_SANCTUARY",
    unlockedThemes: ["COTTAGE_DAY", "LANTERN_GARDEN", "CLOUD_SANCTUARY"],
  })));

  for (const actionType of ["PET_REQUEST", "GOAL_CLAIM", "RETIRE"]) {
    await assertSucceeds(
      aliceDb.collection("users").doc(ALICE_UID).collection("activity_logs").doc(`log_${actionType}`)
        .set(validLogPayload(ALICE_UID, { actionType, title: `Test ${actionType}` }))
    );
  }
});

test("Care rebalance fields: valid poopCount (0..4) and sickDosesRemaining (0..3) succeed, out-of-bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const petRef = aliceDb.collection("users").doc(ALICE_UID).collection("pet").doc("primary");
  await assertSucceeds(petRef.set(validPetPayload(ALICE_UID)));

  await assertSucceeds(
    petRef.update({
      poopPresent: true,
      poopCount: 4,
      sick: true,
      sickDosesRemaining: 3,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertFails(petRef.update({ poopCount: 5, updatedAt: new Date(Date.now() - 300) }));
  await assertFails(petRef.update({ poopCount: -1, updatedAt: new Date(Date.now() - 300) }));
  await assertFails(petRef.update({ sickDosesRemaining: 4, updatedAt: new Date(Date.now() - 300) }));
  await assertFails(petRef.update({ sickDosesRemaining: -1, updatedAt: new Date(Date.now() - 300) }));
});

