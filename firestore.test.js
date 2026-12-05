const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_noranisa_123";
const OTHER_UID = "other_user_456";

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

test("Public visitor can read products, but cannot create, update, or delete products", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(unauthDb.collection("products").get());
  await assertFails(
    unauthDb.collection("products").doc("prod_1").set({
      userId: ADMIN_UID,
      name: "Gaun Silk",
      brand: "Elegan Women by NORANISA",
      category: "Dress & Gaun",
      price: 350000,
      originalPrice: 450000,
      discountPercent: 22,
      material: "Sutera Satin",
      description: "Gaun elegan",
      imageUrl: "https://example.com/img.jpg",
      uploadedByAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Authenticated admin can create, update, and delete valid product without stored id field", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    adminDb.collection("products").doc("prod_silk_01").set({
      userId: ADMIN_UID,
      name: "Aurelia Silk Pleated Maxi Dress",
      brand: "Elegan Women by NORANISA",
      category: "Dress & Gaun",
      price: 389000,
      originalPrice: 520000,
      discountPercent: 25,
      rating: 4.9,
      reviewCount: 142,
      soldCount: 428,
      description: "Gaun maxi elegan",
      material: "Sutera Silk Satin Premium",
      careGuide: "Cuci dengan air dingin",
      fitGuide: "Regular fit",
      imageUrl: "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=800&q=80",
      colors: [{ name: "Rose Blush", hexCode: 0xe8b4b8 }],
      sizes: ["S", "M", "L"],
      tags: ["Best Seller"],
      bestSeller: true,
      newArrival: true,
      uploadedByAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid update preserving userId & createdAt
  await assertSucceeds(
    adminDb.collection("products").doc("prod_silk_01").update({
      price: 350000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    adminDb.collection("products").doc("prod_future").set({
      userId: ADMIN_UID,
      name: "Future Dress",
      brand: "Elegan Women by NORANISA",
      category: "Dress & Gaun",
      price: 200000,
      originalPrice: 200000,
      discountPercent: 0,
      material: "Katun",
      description: "Deskripsi",
      imageUrl: "https://example.com/img.jpg",
      uploadedByAdmin: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user cannot modify or delete admin's product
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(
    otherDb.collection("products").doc("prod_silk_01").update({ price: 1 })
  );
  await assertFails(
    otherDb.collection("products").doc("prod_silk_01").delete()
  );

  // Owner can delete
  await assertSucceeds(
    adminDb.collection("products").doc("prod_silk_01").delete()
  );
});

test("User profile isolation: only owner can read and write users/{uid}", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).set({
      uid: ADMIN_UID,
      displayName: "Admin Norise",
      email: "admin@norisestore.com",
      role: "admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(adminDb.collection("users").doc(ADMIN_UID).get());
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).get());
  await assertFails(unauthDb.collection("users").doc(ADMIN_UID).get());
  await assertFails(
    otherDb.collection("users").doc(ADMIN_UID).update({ displayName: "Hacked" })
  );
});
