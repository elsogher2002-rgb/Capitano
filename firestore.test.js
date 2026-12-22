const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_mgr_1";
const BOB_UID = "bob_mgr_2";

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

function nowTs() {
  return new Date(Date.now() - 1000);
}

test("Unauthenticated users are blocked from all Online League reads and writes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("rooms").where("publicVisible", "==", true).get());
  await assertFails(unauth.collection("champions").where("publicVisible", "==", true).get());
  await assertFails(
    unauth.collection("rooms").doc("room_CAP101").set({
      roomCode: "CAP101",
      roomName: "Egypt Pro",
      leagueId: "egy_1",
      leagueNameAr: "الدوري المصري",
      leagueNameEn: "Egyptian Premier League",
      ownerUid: ALICE_UID,
      ownerName: "Coach Ali",
      memberUids: [ALICE_UID],
      publicVisible: true,
      seasonNumber: 1,
      currentMatchday: 1,
      totalMatchdays: 14,
      cupStage: "Quarter-Final",
      status: "ACTIVE",
      championClubName: "",
      championManagerName: "",
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );
});

test("Room creation, joining, exclusive club claim, and anti-hijack lock work strictly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowTs();
  const roomRef = aliceDb.collection("rooms").doc("room_CAP101");

  // 1. Alice creates room (mirroring OnlineLeagueRepository without @DocumentId `id` key)
  await assertSucceeds(
    roomRef.set({
      roomCode: "CAP101",
      roomName: "دوري الأصدقاء",
      leagueId: "egy_1",
      leagueNameAr: "الدوري المصري الممتاز",
      leagueNameEn: "Egyptian Premier League",
      ownerUid: ALICE_UID,
      ownerName: "كابتن علي",
      memberUids: [ALICE_UID],
      publicVisible: true,
      seasonNumber: 1,
      currentMatchday: 1,
      totalMatchdays: 14,
      cupStage: "Quarter-Final",
      status: "ACTIVE",
      championClubName: "",
      championManagerName: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 2. Owner seeds team Ahly (unclaimed "")
  const ahlyRef = roomRef.collection("teams").doc("eg_ahly");
  await assertSucceeds(
    ahlyRef.set({
      roomId: "room_CAP101",
      clubId: "eg_ahly",
      nameAr: "الأهلي",
      nameEn: "Al Ahly SC",
      shortName: "AHL",
      primaryColorHex: 0xFFD81B24,
      secondaryColorHex: 0xFFFFFFFF,
      overallRating: 80,
      transferBudget: 18000000,
      claimedByUid: "",
      claimedByName: "",
      played: 0,
      won: 0,
      drawn: 0,
      lost: 0,
      goalsFor: 0,
      goalsAgainst: 0,
      points: 0,
      cupActive: true,
      topScorerName: "Wessam Abou Ali",
      topScorerGoals: 0,
      roomPublic: true,
      memberUids: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 3. Alice claims Al Ahly exclusively
  await assertSucceeds(
    ahlyRef.update({
      claimedByUid: ALICE_UID,
      claimedByName: "كابتن علي",
      memberUids: [ALICE_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 4. Bob joins the room cleanly
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_CAP101").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // 5. Bob tries to steal/overwrite Alice's claimed club -> MUST FAIL!
  await assertFails(
    bobDb.collection("rooms").doc("room_CAP101").collection("teams").doc("eg_ahly").update({
      claimedByUid: BOB_UID,
      claimedByName: "Bob Thief",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // 6. Client query alignment: filtered list query succeeds, unfiltered collection query fails
  await assertSucceeds(
    bobDb.collection("rooms").where("publicVisible", "==", true).get()
  );
  await assertFails(
    bobDb.collection("rooms").get()
  );
});

test("Room chat, player-to-player transfers, and terminal state locking behave securely", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowTs();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("rooms").doc("room_ROOM9").set({
      roomCode: "ROOM9",
      roomName: "Premier Room",
      leagueId: "eng_1",
      leagueNameAr: "الدوري الإنجليزي",
      leagueNameEn: "Premier League",
      ownerUid: ALICE_UID,
      ownerName: "Alice",
      memberUids: [ALICE_UID, BOB_UID],
      publicVisible: true,
      seasonNumber: 1,
      currentMatchday: 1,
      totalMatchdays: 14,
      cupStage: "Quarter-Final",
      status: "ACTIVE",
      championClubName: "",
      championManagerName: "",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Chat create & filtered list
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_ROOM9").collection("chat").doc("m1").set({
      roomId: "room_ROOM9",
      senderUid: ALICE_UID,
      senderName: "Alice",
      clubName: "Liverpool",
      message: "جاهز للماتش؟",
      roomPublic: true,
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_ROOM9").collection("chat").where("roomPublic", "==", true).get()
  );

  // Player-to-player transfer offer from Alice to Bob
  const offerRef = aliceDb.collection("rooms").doc("room_ROOM9").collection("transfers").doc("off_1");
  await assertSucceeds(
    offerRef.set({
      roomId: "room_ROOM9",
      fromUid: ALICE_UID,
      fromManagerName: "Alice",
      fromClubId: "en_liv",
      fromClubName: "Liverpool",
      toUid: BOB_UID,
      toClubId: "en_ars",
      toClubName: "Arsenal",
      playerHint: "Star Winger (+2 OVR)",
      fee: 8000000,
      ovrBoost: 2,
      status: "PENDING",
      participantUids: [ALICE_UID, BOB_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Sender Alice cannot self-accept her own offer
  await assertFails(
    offerRef.update({ status: "ACCEPTED", updatedAt: new Date(Date.now() - 200) })
  );

  // Recipient Bob can accept once, and terminal lock blocks re-editing after ACCEPTED
  const bobOfferRef = bobDb.collection("rooms").doc("room_ROOM9").collection("transfers").doc("off_1");
  await assertSucceeds(
    bobOfferRef.update({ status: "ACCEPTED", updatedAt: new Date(Date.now() - 200) })
  );
  await assertFails(
    bobOfferRef.update({ status: "REJECTED", updatedAt: new Date(Date.now() - 100) })
  );
});
