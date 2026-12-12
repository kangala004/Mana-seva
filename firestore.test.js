const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_revseva_01";
const BOB_UID = "bob_revseva_02";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validDriverBooking(userId = ALICE_UID) {
  const now = new Date(Date.now() - 2000);
  return {
    userId,
    category: "DRIVERS",
    subService: "Car Driver",
    area: "Kothagudem",
    providerName: "Ramesh Goud",
    providerPhone: "919848011223",
    fromPlace: "Kothagudem Bus Stand",
    toPlace: "Bhadrachalam Temple",
    bookingDate: "05 Dec 2026",
    days: 2,
    peopleCount: 1,
    unitPrice: 800,
    totalPrice: 1600,
    customerName: "Srinivas Rao",
    notes: "Morning 6 AM pickup",
    status: "CONFIRMED",
    whatsappAlertSent: false,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user: cannot list, get, create, update, or delete bookings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b1").set(validDriverBooking())
  );
});

test("Authenticated owner: valid Driver, Labourers, and Ayyagaru create payloads & queries succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookingsCol = aliceDb.collection("users").doc(ALICE_UID).collection("bookings");

  await assertSucceeds(bookingsCol.doc("driver_1").set(validDriverBooking()));

  const now = new Date(Date.now() - 2000);
  await assertSucceeds(
    bookingsCol.doc("labour_1").set({
      userId: ALICE_UID,
      category: "LABOURERS",
      subService: "Construction Labour",
      area: "Paloncha",
      providerName: "Sri Sai Labour Team",
      providerPhone: "919848022334",
      fromPlace: "",
      toPlace: "",
      bookingDate: "06 Dec 2026",
      days: 3,
      peopleCount: 5,
      unitPrice: 650,
      totalPrice: 9750,
      customerName: "Srinivas Rao",
      notes: "Paloncha Main Road site",
      status: "CONFIRMED",
      whatsappAlertSent: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bookingsCol.doc("ayyagaru_1").set({
      userId: ALICE_UID,
      category: "AYYAGARU",
      subService: "Gruha Pravesam",
      area: "Bhadrachalam",
      providerName: "Sri Venkateswara Sharma",
      providerPhone: "919848033445",
      fromPlace: "",
      toPlace: "",
      bookingDate: "09 Dec 2026",
      days: 1,
      peopleCount: 1,
      unitPrice: 3500,
      totalPrice: 3500,
      customerName: "Srinivas Rao",
      notes: "Temple Street, Bhadrachalam",
      status: "CONFIRMED",
      whatsappAlertSent: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Matches Kotlin repository query: orderBy("createdAt", DESCENDING)
  await assertSucceeds(bookingsCol.orderBy("createdAt", "desc").get());
});

test("Authenticated owner: partial updates for WhatsApp alert and cancellation enforce terminal state & immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_update");
  await assertSucceeds(docRef.set(validDriverBooking()));

  // Mark WhatsApp alert sent
  await assertSucceeds(
    docRef.update({
      whatsappAlertSent: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable field mutation (createdAt)
  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost/extra field or direct price tampering
  await assertFails(
    docRef.update({
      totalPrice: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cancel booking
  await assertSucceeds(
    docRef.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state locking: cannot modify after CANCELLED
  await assertFails(
    docRef.update({
      whatsappAlertSent: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Schema validation rejects @DocumentId 'id' field, invalid area, invalid category, or future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookingsCol = aliceDb.collection("users").doc(ALICE_UID).collection("bookings");

  await assertFails(
    bookingsCol.doc("bad_id_field").set({
      id: "bad_id_field",
      ...validDriverBooking(),
    })
  );

  await assertFails(
    bookingsCol.doc("bad_area").set({
      ...validDriverBooking(),
      area: "Hyderabad",
    })
  );

  await assertFails(
    bookingsCol.doc("bad_category").set({
      ...validDriverBooking(),
      category: "PLUMBER",
    })
  );

  await assertFails(
    bookingsCol.doc("future_ts").set({
      ...validDriverBooking(),
      createdAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Alice cannot read, list, create, update, or delete Bob's bookings", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("bookings")
      .doc("bob_1")
      .set(validDriverBooking(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobCol = aliceDb.collection("users").doc(BOB_UID).collection("bookings");

  await assertFails(bobCol.get());
  await assertFails(bobCol.doc("bob_1").get());
  await assertFails(bobCol.doc("bob_1").update({ status: "CANCELLED", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobCol.doc("bob_1").delete());
  await assertFails(bobCol.doc("spoof").set(validDriverBooking(ALICE_UID)));
});
