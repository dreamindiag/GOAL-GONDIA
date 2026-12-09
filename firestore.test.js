const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_gondia_123";
const BOB_UID = "bob_gondia_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Suresh Bisen",
    mobile: "9422104419",
    villageAddress: "Mehatakheda, Post Kadikasa, Ta. Deori, Dist. Gondia - 441901",
    walletId: "GG-4419",
    walletBalance: 5,
    totalEarned: 5,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validOrder(uid, ts) {
  return {
    userId: uid,
    orderCode: "ORD-441901",
    itemsSummary: "1x Tata Tea Agni (250g), 1x Everest Haldi (100g)",
    netPaid: 104,
    walletUsed: 0,
    cashbackEarn: 6,
    cashbackCredited: false,
    orderChannel: "ONLINE_APP",
    paymentMethod: "Cash on Delivery (COD)",
    deliveryAddress: "Mehatakheda, Kadikasa, Deori - 441901",
    step: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any Goal Gondia collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cscTokens").get()
  );
});

test("UserProfile: owner create/update succeeds; shadow fields, future timestamps, and cross-user reads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Profile partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Suresh R. Bisen",
      mobile: "9422104419",
      villageAddress: "Kadikasa, Deori - 441901",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Wallet balance credit partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      walletBalance: 15,
      totalEarned: 15,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field injection rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 300),
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      walletBalance: 20,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      walletBalance: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("KiranaOrders: owner create, list, step advance, and terminal step 4 lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const orderRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("orders")
    .doc("order_1");

  await assertSucceeds(orderRef.set(validOrder(ALICE_UID, created)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );

  // Reject extra @DocumentId 'id' field on fresh create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("order_bad_id")
      .set({ ...validOrder(ALICE_UID, created), id: "order_bad_id" })
  );

  // Advance step 0 -> 4 and mark cashbackCredited = true
  await assertSucceeds(
    orderRef.update({
      step: 4,
      cashbackCredited: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: once step == 4, any further update fails
  await assertFails(
    orderRef.update({
      step: 4,
      cashbackCredited: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user list denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
});

test("WalletLedger, ShopVouchers (min Rs.10 + terminal lock), and CscTokens", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Ledger create succeeds; update/delete denied
  const ledgerRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("ledger")
    .doc("tx_1");
  await assertSucceeds(
    ledgerRef.set({
      userId: ALICE_UID,
      entryType: "CREDIT",
      amount: 5,
      title: "Welcome Bonus",
      createdAt: created,
    })
  );
  await assertFails(ledgerRef.update({ amount: 500 }));
  await assertFails(ledgerRef.delete());

  // Voucher below ₹10 fails; ₹10+ succeeds; REDEEMED locks terminally
  const vouchersCol = aliceDb.collection("users").doc(ALICE_UID).collection("vouchers");
  await assertFails(
    vouchersCol.doc("v_small").set({
      userId: ALICE_UID,
      voucherCode: "GG-1001",
      amount: 5,
      redeemChoice: "HAND_CASH",
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    vouchersCol.doc("v_valid").set({
      userId: ALICE_UID,
      voucherCode: "GG-4821",
      amount: 10,
      redeemChoice: "HAND_CASH",
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    vouchersCol.doc("v_valid").update({
      status: "REDEEMED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    vouchersCol.doc("v_valid").update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // CSC Token create, list, advance status, terminal READY lock
  const cscRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("cscTokens")
    .doc("csc_1");
  await assertSucceeds(
    cscRef.set({
      userId: ALICE_UID,
      tokenCode: "CSC-GG-4192",
      serviceId: "csc_712",
      serviceTitle: "Digital 7/12 Utara & 8A Satbara",
      applicantName: "Suresh Bisen",
      mobile: "9422104419",
      village: "Mehatakheda (441901)",
      referenceNo: "Gat No. 142/2",
      documentLabel: "aadhaar_satbara.jpg",
      status: "SUBMITTED",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cscTokens").get()
  );
  await assertSucceeds(
    cscRef.update({
      status: "READY",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    cscRef.update({
      status: "PROCESSING",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
