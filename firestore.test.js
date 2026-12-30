const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validItemPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    category: "BOOK",
    title: "Обломов",
    creator: "Иван Гончаров",
    description: "Классический русский роман",
    status: "ACTIVE",
    rating: 10,
    year: "1859",
    genre: "Классика",
    coverUrl: "",
    spineColorHex: "#8C3B2B",
    accentColorHex: "#E6C16C",
    pageCount: 512,
    currentProgress: 120,
    featuredOnShelf: true,
    shelfOrder: 1,
    notes: "Любимая книга",
    sampleContent: "В Гороховой улице, в одном из больших домов...",
    localFileUri: "",
    localFileName: "",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users cannot read or write user shelves", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("items").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("items").doc("item_1").set(validItemPayload(ALICE_UID))
  );
});

test("Owner can create, list, partially update, and delete library items", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const itemRef = aliceDb.collection("users").doc(ALICE_UID).collection("items").doc("item_1");

  await assertSucceeds(itemRef.set(validItemPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("items").get());

  await assertSucceeds(
    itemRef.update({
      status: "DONE",
      rating: 9,
      currentProgress: 512,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    itemRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("items").doc("item_2").set(
      validItemPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Reject @DocumentId field inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("items").doc("item_3").set(
      validItemPayload(ALICE_UID, { id: "item_3" })
    )
  );

  // Reject invalid rating
  await assertFails(
    itemRef.update({
      rating: 11,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    itemRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(itemRef.delete());
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("items").doc("bob_item").set(validItemPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("items").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("items").doc("bob_item").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("items").doc("bob_item").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can manage bookmarks and profile settings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Читатель",
      readingGoalYearly: 24,
      shelfTheme: "CELESTIAL",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      userId: ALICE_UID,
      itemId: "item_1",
      itemTitle: "Обломов",
      locationLabel: "стр. 42",
      quoteText: "Где же человек? Где его цельность?",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});
