const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_genz_101";
const BOB_UID = "bob_genz_202";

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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("posts").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("stories").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("customSigns").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("chats").where("memberUids", "array-contains", ALICE_UID).get());
});

test("Users & Private Settings: owner CRUD succeeds, PII isolated, unfiltered list denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Luna",
      handle: "@luna.vibes",
      bio: "Throwing neon signs",
      mood: "Vibing",
      moodEmoji: "✨",
      themeId: "NEON_OBSIDIAN",
      discoverable: true,
      followersCount: 120,
      followingCount: 45,
      streakCount: 7,
      favoriteSigns: ["heart_lock", "spark_snap"],
      badges: ["Day One"],
      creatorStatus: "Sign Architect",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("settings").set({
      userId: ALICE_UID,
      email: "luna@example.com",
      privateAccount: false,
      darkTheme: true,
      showActivityStatus: true,
      disappearingDefault: false,
      notificationsEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can read Alice's public profile and query discoverable users
  await assertSucceeds(bobDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(bobDb.collection("users").where("discoverable", "==", true).get());

  // Unfiltered user list rejected
  await assertFails(bobDb.collection("users").get());

  // Bob CANNOT read or edit Alice's private settings PII
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("private").doc("settings").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ bio: "Hacked", updatedAt: new Date(Date.now() - 500) }));

  // Alice partial update succeeds; immutable createdAt change fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mood: "Hyper",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Posts, Reactions & Comments: Kotlin payloads, @DocumentId guard, and query filters", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Valid public post
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Luna",
      authorHandle: "@luna.vibes",
      caption: "Midnight skate sesh",
      mediaType: "PHOTO",
      imageKey: "img_feed_skate",
      filterName: "Cyber Neon",
      tags: ["#skate", "#vibesign"],
      visibility: "PUBLIC",
      totalReactions: 0,
      commentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject @DocumentId "id" key and future timestamp
  await assertFails(
    aliceDb.collection("posts").doc("post_bad").set({
      id: "post_bad",
      authorId: ALICE_UID,
      authorName: "Luna",
      authorHandle: "@luna.vibes",
      caption: "Bad id field",
      mediaType: "PHOTO",
      visibility: "PUBLIC",
      totalReactions: 0,
      commentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("posts").doc("post_future").set({
      authorId: ALICE_UID,
      authorName: "Luna",
      authorHandle: "@luna.vibes",
      caption: "Future",
      mediaType: "TEXT",
      visibility: "PUBLIC",
      totalReactions: 0,
      commentsCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: now,
    })
  );

  // Filtered PUBLIC list succeeds; unfiltered list fails
  await assertSucceeds(bobDb.collection("posts").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("posts").get());

  // Bob reacts with a VibeSign and bumps counter
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("reactions").doc(BOB_UID).set({
      userId: BOB_UID,
      postId: "post_1",
      signId: "spark_snap",
      signName: "Spark Snap",
      signGlyph: "🫰⚡",
      category: "Excitement",
      visibility: "PUBLIC",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      totalReactions: 1,
      topSignGlyph: "🫰⚡",
      topSignName: "Spark Snap",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot hijack caption
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      caption: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob comments
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Kai",
      authorHandle: "@kai.flux",
      text: "Unreal glow!",
      signId: "spark_snap",
      signGlyph: "🫰⚡",
      visibility: "PUBLIC",
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Stories & CustomSigns: visibility isolation and owner-only delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("stories").doc("story_cf").set({
      authorId: ALICE_UID,
      authorName: "Luna",
      authorHandle: "@luna.vibes",
      caption: "Close friends only",
      imageKey: "img_feed_studio",
      visibility: "CLOSE_FRIENDS",
      viewCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("stories").doc("story_cf").get());
  await assertSucceeds(aliceDb.collection("stories").where("authorId", "==", ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("customSigns").doc("sign_1").set({
      creatorId: ALICE_UID,
      creatorName: "Luna",
      name: "Neon Halo",
      slangMeaning: "Main character energy tonight",
      category: "Mood",
      gestureGlyph: "🫶✨",
      auraSymbol: "⚡",
      motionStyle: "ORBIT",
      accentHex: "#B565FF",
      usageCount: 1,
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("customSigns").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("customSigns").doc("sign_1").delete());
});

test("Chats & Messages: membership enforcement and denormalized query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_1").set({
      title: "Neon Squad",
      chatType: "GROUP",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      themeId: "NEON_PURPLE",
      streakCount: 12,
      disappearingHours: 24,
      lastMessageText: "Drop your evening sign!",
      lastMessageSignGlyph: "🫰⚡",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("chats").doc("chat_1").collection("messages").doc("msg_1").set({
      chatId: "chat_1",
      senderId: BOB_UID,
      senderName: "Kai",
      memberUids: [ALICE_UID, BOB_UID],
      messageType: "SIGN_BURST",
      text: "Locked in for tonight!",
      signId: "pinky_link",
      signGlyph: "🤙🔗",
      signName: "Pinky Link",
      ephemeral: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Member query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("chats").doc("chat_1").collection("messages")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );
  await assertFails(bobDb.collection("chats").doc("chat_1").collection("messages").get());
});

test("VentPosts & Discord CommunityChannels: public query parity, reactions, and owner delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("ventPosts").doc("vent_1").set({
      authorId: ALICE_UID,
      displayAlias: "Chaotic Bestie #404",
      anonymousMode: true,
      slangPrompt: "Lowkey crashing out",
      moodLevel: "CRASH_OUT",
      text: "Three deadlines and WiFi decided to take a nap fr",
      signGlyph: "💀👋",
      relatableCount: 0,
      supportCount: 0,
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("ventPosts").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("ventPosts").get());
  await assertSucceeds(
    bobDb.collection("ventPosts").doc("vent_1").update({
      relatableCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("ventPosts").doc("vent_1").delete());

  await assertSucceeds(
    aliceDb.collection("communityChannels").doc("chan_1").set({
      serverName: "VibeSign HQ",
      channelName: "#vent-and-rant",
      topic: "Let it all out in Gen Z slang",
      channelKind: "TEXT",
      activeVoiceCount: 2,
      creatorId: ALICE_UID,
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("communityChannels").doc("chan_1").collection("messages").doc("cm_1").set({
      channelId: "chan_1",
      senderId: BOB_UID,
      senderName: "Kai",
      senderHandle: "@kai.flux",
      roleTag: "Night Owl",
      text: "It's giving survival mode today tbh",
      signGlyph: "🫠🌊",
      reactionCount: 0,
      visibility: "PUBLIC",
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    bobDb.collection("communityChannels").doc("chan_1").collection("messages")
      .where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bobDb.collection("communityChannels").doc("chan_1").collection("messages").get());
});

test("Aura Points & GameRooms: positive/negative aura updates, public query parity, challenge flow", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Luna",
      handle: "@luna.aura",
      discoverable: true,
      auraPoints: 200,
      auraTier: "Rising Aura",
      gamesWon: 2,
      gamesLost: 0,
      timeSpentMinutes: 15,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Negative aura update allowed when losing a game
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      auraPoints: -50,
      auraTier: "Negative Aura",
      gamesLost: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("gameRooms").doc("room_1").set({
      title: "Midnight Sign Battle",
      hostId: ALICE_UID,
      hostName: "Luna",
      gameType: "SIGN_MATCH",
      levelNumber: 1,
      stakeAura: 100,
      status: "OPEN",
      participantUids: [ALICE_UID],
      participantNames: ["Luna"],
      hostScore: 420,
      challengerScore: 0,
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("gameRooms").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("gameRooms").get());

  // Bob joins & submits challenge score
  await assertSucceeds(
    bobDb.collection("gameRooms").doc("room_1").update({
      status: "FINISHED",
      participantUids: [ALICE_UID, BOB_UID],
      participantNames: ["Luna", "Kai"],
      challengerId: BOB_UID,
      challengerName: "Kai",
      challengerScore: 510,
      winnerId: BOB_UID,
      winnerName: "Kai",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot delete Alice's room
  await assertFails(bobDb.collection("gameRooms").doc("room_1").delete());
});
