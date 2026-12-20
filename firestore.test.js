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

function nowPast() {
  return new Date(Date.now() - 2000);
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = nowPast();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("medicamentos").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("tomas").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("registros_presion").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nombreUsuario: "Papá",
      modoOscuro: false,
      tamanoLetra: "NORMAL",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Owner can create, read, and partially update user profile; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nombreUsuario: "Papá",
      modoOscuro: false,
      tamanoLetra: "NORMAL",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nombreUsuario: "Don José",
      modoOscuro: true,
      tamanoLetra: "GRANDE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field & invalid enum rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      tamanoLetra: "GIGANTE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nombreUsuario: "Papá",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ nombreUsuario: "Hack", updatedAt: nowPast() }));
  // Listing /users is forbidden
  await assertFails(aliceDb.collection("users").get());
});

test("Medicamentos: valid create, list, update, delete; rejects id field & cross-user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("medicamentos");

  await assertSucceeds(
    col.doc("med-1").set({
      userId: ALICE_UID,
      nombre: "Losartán",
      dosis: "50 mg · 1 tableta",
      paraQue: "Presión arterial",
      horarios: ["08:00", "20:00"],
      dias: ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"],
      color: "BLANCO",
      forma: "OVALADA",
      nota: "Con un vaso de agua",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(col.get());
  await assertSucceeds(
    col.doc("med-1").update({
      dosis: "100 mg · 1 tableta",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // @DocumentId `id` field inside body must fail
  await assertFails(
    col.doc("med-2").set({
      id: "med-2",
      userId: ALICE_UID,
      nombre: "Extra",
      dosis: "5 mg",
      paraQue: "",
      horarios: ["08:00"],
      dias: ["MONDAY"],
      color: "AZUL",
      forma: "REDONDA",
      nota: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Immutable createdAt cannot change
  await assertFails(
    col.doc("med-1").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("medicamentos").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("medicamentos").doc("med-1").delete());

  await assertSucceeds(col.doc("med-1").delete());
});

test("Tomas: owner create, filtered query by fecha, status update; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("tomas");

  await assertSucceeds(
    col.doc("2026-12-19_med-1_0800").set({
      userId: ALICE_UID,
      medicamentoId: "med-1",
      fecha: "2026-12-19",
      hora: "08:00",
      estado: "PENDIENTE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Matches Kotlin query: .whereEqualTo("fecha", fechaIso)
  await assertSucceeds(col.where("fecha", "==", "2026-12-19").get());

  await assertSucceeds(
    col.doc("2026-12-19_med-1_0800").update({
      estado: "TOMADA",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot mutate hora or medicamentoId
  await assertFails(
    col.doc("2026-12-19_med-1_0800").update({
      hora: "09:00",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid estado rejected
  await assertFails(
    col.doc("2026-12-19_med-1_0800").update({
      estado: "DESCONOCIDO",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tomas").where("fecha", "==", "2026-12-19").get());
});

test("Registros de presión: bounds validation & owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("registros_presion");

  await assertSucceeds(
    col.doc("pres-1").set({
      userId: ALICE_UID,
      sistolica: 122,
      diastolica: 78,
      pulso: 69,
      fechaHoraIso: "2026-12-19T08:25:00",
      brazo: "IZQUIERDO",
      nota: "En reposo",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Out-of-range systolic rejected
  await assertFails(
    col.doc("pres-bad").set({
      userId: ALICE_UID,
      sistolica: 999,
      diastolica: 78,
      pulso: 69,
      fechaHoraIso: "2026-12-19T08:25:00",
      brazo: "IZQUIERDO",
      nota: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Query matches Kotlin: .orderBy("fechaHoraIso", DESC)
  await assertSucceeds(col.orderBy("fechaHoraIso", "desc").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("registros_presion").get());
});
