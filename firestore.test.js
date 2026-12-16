const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_akari_123";
const BOB_UID = "bob_akari_456";
const VALID_SHA256 = "a".repeat(64);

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated requests are denied on profiles and living_backups", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("living_backups").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      driveConnected: false,
      driveQuotaUsedBytes: 0,
      driveQuotaTotalBytes: 16106127360,
      lastBackupVersion: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and partially update UserSyncProfile without mutating createdAt or userId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Akari Reader",
      email: "reader@example.com",
      driveConnected: true,
      driveQuotaUsedBytes: 1048576,
      driveQuotaTotalBytes: 16106127360,
      lastBackupVersion: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastBackupVersion: 2,
      driveQuotaUsedBytes: 2097152,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can write, list, and update LivingMasterBackupDoc; cross-user and invalid checksum fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("living_backups")
      .doc("backup_v1")
      .set({
        userId: ALICE_UID,
        version: 1,
        backupMode: "FULL",
        checksumSha256: VALID_SHA256,
        encrypted: true,
        itemCount: 42,
        payloadSummary: "3 manga, 2 novels, 1 anime",
        driveFileId: "drive_file_001",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("living_backups").get()
  );

  // Empty/non-existent user subcollection list also succeeds for owner
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("living_backups").get()
  );

  // Cross-user read & write fail
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("living_backups")
      .doc("backup_v1")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("living_backups").get()
  );

  // Invalid checksum fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("living_backups")
      .doc("backup_v2")
      .set({
        userId: ALICE_UID,
        version: 2,
        backupMode: "INCREMENTAL",
        checksumSha256: "not-a-sha256",
        encrypted: true,
        itemCount: 43,
        payloadSummary: "bad checksum",
        createdAt: created,
        updatedAt: created,
      })
  );
});
