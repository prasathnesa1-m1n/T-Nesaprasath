const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const FARMER_UID = "farmer_101";
const OWNER_UID = "owner_202";
const OTHER_UID = "other_303";
const ADMIN_UID = "admin_999";
const ADMIN_EMAIL = "prasathnesa1@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

function validUserPayload(uid, role = "FARMER") {
  const now = pastDate(5000);
  return {
    userId: uid,
    fullName: "Karthik Sundaram",
    mobileNumber: "+919876543210",
    email: "karthik@example.com",
    village: "Orathanadu",
    district: "Thanjavur",
    state: "Tamil Nadu",
    preferredLanguage: "ta",
    role,
    savedTractorIds: [],
    favouriteOwnerIds: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validTractorPayload(ownerId, verificationStatus = "PENDING") {
  const now = pastDate(5000);
  return {
    ownerId,
    ownerName: "Muthuvel Farms",
    brand: "Mahindra",
    model: "575 DI XP Plus",
    manufacturingYear: 2023,
    horsepower: 47,
    registrationNumber: "TN-49-AB-4321",
    village: "Kumbakonam",
    district: "Thanjavur",
    state: "Tamil Nadu",
    latitude: 10.9601,
    longitude: 79.3845,
    serviceRadiusKm: 25,
    services: ["LAND_PLOUGHING", "ROTAVATOR"],
    attachments: ["ROTAVATOR_BLADE", "CULTIVATOR_TINES"],
    hourlyRate: 850,
    halfDayRate: 3000,
    fullDayRate: 5600,
    perAcreRate: 1400,
    fuelIncluded: true,
    operatorAvailable: true,
    transportAvailable: true,
    operatorChargePerHour: 150,
    fuelChargePerHour: 0,
    transportFlatFee: 250,
    workingHours: "06:00 AM - 07:00 PM",
    availableNow: true,
    activeListing: true,
    demoListing: false,
    verificationStatus,
    ratingAvg: 0,
    ratingCount: 0,
    rcDocLabel: "RC_TN49AB4321.pdf",
    idProofLabel: "Aadhaar_Verified",
    createdAt: now,
    updatedAt: now,
  };
}

function validBookingPayload(farmerId, ownerId, tractorId) {
  const now = pastDate(5000);
  return {
    farmerId,
    farmerName: "Karthik Sundaram",
    ownerId,
    ownerName: "Muthuvel Farms",
    tractorId,
    tractorTitle: "Mahindra 575 DI XP Plus",
    serviceType: "ROTAVATOR",
    attachments: ["ROTAVATOR_BLADE"],
    tractorCount: 1,
    emergencyRequest: false,
    pricingModel: "PER_ACRE",
    landSizeAcres: 3.5,
    durationHours: 4,
    bookingDate: "2026-12-12",
    startTime: "07:00 AM",
    fieldAddress: "East Canal Road, Orathanadu, Thanjavur",
    fieldLatitude: 10.6319,
    fieldLongitude: 79.2557,
    operatorRequested: true,
    specialInstructions: "Wet paddy land after rain",
    baseAmount: 4900,
    fuelCharge: 0,
    operatorCharge: 600,
    equipmentCharge: 350,
    transportCharge: 250,
    platformFee: 305,
    taxAmount: 183,
    totalAmount: 6588,
    status: "PENDING",
    paymentMethod: "UPI",
    paymentStatus: "UNPAID",
    statusHistory: ["PENDING"],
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

// --- 1. UNAUTHENTICATED DENIAL ---
test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(FARMER_UID).get());
  await assertFails(db.collection("tractors").where("verificationStatus", "==", "APPROVED").get());
  await assertFails(db.collection("bookings").where("farmerId", "==", FARMER_UID).get());
  await assertFails(db.collection("notifications").where("recipientId", "==", FARMER_UID).get());
  await assertFails(db.collection("complaints").where("reporterId", "==", FARMER_UID).get());
});

// --- 2. USER PROFILE PII ISOLATION & ANTI-PRIVILEGE ESCALATION ---
test("User profile: owner CRUD succeeds, cross-user PII read fails, admin role self-assign fails", async () => {
  const farmerDb = testEnv.authenticatedContext(FARMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    farmerDb.collection("users").doc(FARMER_UID).set(validUserPayload(FARMER_UID, "FARMER"))
  );

  // Partial update allowed
  await assertSucceeds(
    farmerDb.collection("users").doc(FARMER_UID).update({
      village: "Pattukkottai",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user PII read must fail
  await assertFails(otherDb.collection("users").doc(FARMER_UID).get());
  await assertFails(otherDb.collection("users").get());

  // Self-assigning ADMIN role must fail
  await assertFails(
    otherDb.collection("users").doc(OTHER_UID).set(validUserPayload(OTHER_UID, "ADMIN"))
  );

  // Ghost field shadow write must fail
  await assertFails(
    farmerDb.collection("users").doc(FARMER_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
});

// --- 3. EMAIL SPOOFING PROTECTION & BOOTSTRAPPED ADMIN ---
test("Admin access requires verified admin email; unverified email spoofing fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(FARMER_UID).set(validUserPayload(FARMER_UID));
  });

  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  await assertFails(spoofedDb.collection("users").get());

  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(adminDb.collection("users").get());
});

// --- 4. TRACTORS MARKETPLACE: VERIFICATION GATE & QUERY ALIGNMENT ---
test("Tractors: owner submits PENDING, cannot self-approve; admin approves; farmer queries APPROVED only", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const farmerDb = testEnv.authenticatedContext(FARMER_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Non-admin cannot create directly as APPROVED
  await assertFails(
    ownerDb.collection("tractors").doc("t_bad").set(validTractorPayload(OWNER_UID, "APPROVED"))
  );

  // Owner submits as PENDING
  await assertSucceeds(
    ownerDb.collection("tractors").doc("t_1").set(validTractorPayload(OWNER_UID, "PENDING"))
  );

  // Owner cannot self-approve on update
  await assertFails(
    ownerDb.collection("tractors").doc("t_1").update({
      verificationStatus: "APPROVED",
      updatedAt: pastDate(1000),
    })
  );

  // Farmer cannot read PENDING tractor of another owner
  await assertFails(farmerDb.collection("tractors").doc("t_1").get());

  // Unfiltered tractors list by farmer fails
  await assertFails(farmerDb.collection("tractors").get());

  // Admin approves tractor
  await assertSucceeds(
    adminDb.collection("tractors").doc("t_1").update({
      verificationStatus: "APPROVED",
      updatedAt: pastDate(1000),
    })
  );

  // Farmer filtered query for APPROVED succeeds
  await assertSucceeds(
    farmerDb.collection("tractors").where("verificationStatus", "==", "APPROVED").get()
  );

  // Owner filtered query for own tractors succeeds
  await assertSucceeds(
    ownerDb.collection("tractors").where("ownerId", "==", OWNER_UID).get()
  );
});

// --- 5. BOOKINGS: LIFECYCLE, ISOLATION, TERMINAL STATE LOCK & CHAT ---
test("Bookings: create, owner status updates, terminal lock, and booking chat isolation", async () => {
  const farmerDb = testEnv.authenticatedContext(FARMER_UID).firestore();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    farmerDb.collection("bookings").doc("b_1").set(validBookingPayload(FARMER_UID, OWNER_UID, "t_1"))
  );

  // Unrelated user cannot read or list booking
  await assertFails(otherDb.collection("bookings").doc("b_1").get());
  await assertFails(otherDb.collection("bookings").get());

  // Farmer & Owner filtered queries succeed
  await assertSucceeds(farmerDb.collection("bookings").where("farmerId", "==", FARMER_UID).get());
  await assertSucceeds(ownerDb.collection("bookings").where("ownerId", "==", OWNER_UID).get());

  // Owner accepts and completes booking
  await assertSucceeds(
    ownerDb.collection("bookings").doc("b_1").update({
      status: "ACCEPTED",
      statusHistory: ["PENDING", "ACCEPTED"],
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    ownerDb.collection("bookings").doc("b_1").update({
      status: "WORK_COMPLETED",
      statusHistory: ["PENDING", "ACCEPTED", "WORK_COMPLETED"],
      updatedAt: pastDate(500),
    })
  );

  // Terminal state lock: farmer/owner cannot modify after WORK_COMPLETED
  await assertFails(
    farmerDb.collection("bookings").doc("b_1").update({
      status: "CANCELLED",
      statusHistory: ["PENDING", "ACCEPTED", "WORK_COMPLETED", "CANCELLED"],
      updatedAt: pastDate(200),
    })
  );

  // Chat messages scoped by participantUids
  await assertSucceeds(
    farmerDb.collection("bookings").doc("b_1").collection("messages").doc("m_1").set({
      bookingId: "b_1",
      participantUids: [FARMER_UID, OWNER_UID],
      senderId: FARMER_UID,
      senderName: "Karthik",
      text: "Please reach East Canal Gate by 7 AM",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    ownerDb
      .collection("bookings")
      .doc("b_1")
      .collection("messages")
      .where("participantUids", "array-contains", OWNER_UID)
      .get()
  );
  await assertFails(
    otherDb.collection("bookings").doc("b_1").collection("messages").get()
  );
  await assertFails(
    otherDb.collection("bookings").doc("b_1").collection("messages").doc("m_1").get()
  );
});

// --- 6. MAINTENANCE, NOTIFICATIONS, REVIEWS, COMPLAINTS, PLATFORM CONFIG ---
test("Subcollections and supporting collections enforce strict ownership and bounds", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const farmerDb = testEnv.authenticatedContext(FARMER_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Owner maintenance record
  const now = pastDate(3000);
  await assertSucceeds(
    ownerDb.collection("users").doc(OWNER_UID).collection("maintenance").doc("mnt_1").set({
      ownerId: OWNER_UID,
      tractorId: "t_1",
      tractorTitle: "Mahindra 575 DI",
      serviceTitle: "Engine Oil & Filter Change",
      serviceDate: "2026-12-09",
      nextDueDate: "2027-03-09",
      costAmount: 2400,
      notes: "Used 15W-40 genuine oil",
      status: "COMPLETED",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(ownerDb.collection("users").doc(OWNER_UID).collection("maintenance").get());
  await assertFails(farmerDb.collection("users").doc(OWNER_UID).collection("maintenance").get());

  // Notifications
  await assertSucceeds(
    farmerDb.collection("notifications").doc("n_1").set({
      recipientId: OWNER_UID,
      senderId: FARMER_UID,
      title: "New Booking Request",
      body: "Karthik requested Rotavator for 3.5 acres",
      category: "BOOKING",
      readStatus: false,
      relatedBookingId: "b_1",
      createdAt: now,
    })
  );
  await assertSucceeds(
    ownerDb.collection("notifications").where("recipientId", "==", OWNER_UID).get()
  );
  await assertSucceeds(
    ownerDb.collection("notifications").doc("n_1").update({ readStatus: true })
  );
  await assertFails(farmerDb.collection("notifications").doc("n_1").get());

  // Reviews
  await assertSucceeds(
    farmerDb.collection("reviews").doc("r_1").set({
      tractorId: "t_1",
      bookingId: "b_1",
      farmerId: FARMER_UID,
      farmerName: "Karthik",
      ownerId: OWNER_UID,
      rating: 5,
      comment: "Punctual operator and clean ploughing!",
      visible: true,
      createdAt: now,
    })
  );
  await assertSucceeds(farmerDb.collection("reviews").where("visible", "==", true).get());

  // Complaints & Admin resolution
  await assertSucceeds(
    farmerDb.collection("complaints").doc("c_1").set({
      reporterId: FARMER_UID,
      reporterName: "Karthik",
      targetUserId: OWNER_UID,
      targetName: "Muthuvel Farms",
      bookingId: "b_1",
      category: "PRICING_DISPUTE",
      description: "Extra fuel charge was discussed on field.",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("complaints").doc("c_1").update({
      status: "RESOLVED",
      adminResolution: "Verified transparent invoice with both parties.",
      updatedAt: pastDate(500),
    })
  );

  // Platform config: admin writes, signed-in reads
  await assertFails(
    farmerDb.collection("platformConfig").doc("default").set({
      commissionPercent: 0,
      taxPercent: 0,
      promoBannerTitle: "Hack",
      promoBannerSubtitle: "Hack",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("platformConfig").doc("default").set({
      commissionPercent: 5,
      taxPercent: 5,
      promoBannerTitle: "Kuruvai Season Special",
      promoBannerSubtitle: "Zero platform fee on your first Rotavator booking",
      updatedAt: now,
    })
  );
  await assertSucceeds(farmerDb.collection("platformConfig").doc("default").get());

  // Future timestamp tampering must fail
  await assertFails(
    farmerDb.collection("reviews").doc("r_future").set({
      tractorId: "t_1",
      bookingId: "b_1",
      farmerId: FARMER_UID,
      farmerName: "Karthik",
      ownerId: OWNER_UID,
      rating: 5,
      comment: "Future timestamp attack",
      visible: true,
      createdAt: new Date(Date.now() + 60000),
    })
  );
});
