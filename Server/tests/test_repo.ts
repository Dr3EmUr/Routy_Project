// Server/src/test.ts
import { prisma } from "../src/db.js";

// Importa le funzioni dal repository Utente (adatta il nome del file se lo hai chiamato diversamente)
import {
  numViaggiCompletati,
  numTotaleViaggi,
  visualizzaPOIUtenteTotali,
  getXPTotali,
  getPercentMusei,
  getPercentMonumenti,
  getPercentNatura,
  getPercentSvago,
  aggiornaPassword,
  modificaCredenziali,
  eliminaUtente,
} from "../src/repositories/utenteRepository.js";

// Importa le funzioni dal repository POI
import {
  upsertPOI,
  getTuttiIPOI,
  aggiungiPOIAViaggio,
  getPOIDiUnViaggio,
  convalidaTappaEAggiornaXP,
  getPOIVicini,
  consigliaPOIPerUtente,
  getStatistichePOIUtente,
} from "../src/repositories/poiRepository.js";

async function puliziaPreventiva() {
  const idsPoiTest = [
    "poi_test_colosseo",
    "poi_test_villa_borghese",
    "poi_test_uffizi",
    "poi_test_parco_avventura",
  ];

  // Elimina eventuali tappe e viaggi legati agli utenti di test precedenti
  await prisma.pOI_Viaggio.deleteMany({
    where: { PoiId: { in: idsPoiTest } },
  });

  await prisma.viaggio.deleteMany({
    where: {
      user: {
        Username: { in: ["mario_test_routy", "mario_rossi_updated", "utente_temp_delete"] },
      },
    },
  });

  await prisma.user.deleteMany({
    where: {
      Username: { in: ["mario_test_routy", "mario_rossi_updated", "utente_temp_delete"] },
    },
  });

  await prisma.puntoDiInteresse.deleteMany({
    where: { PoiId: { in: idsPoiTest } },
  });
}

async function runTests() {
  console.log("====================================================");
  console.log("🚀 AVVIO TEST COMPLETO REPOSITORY ROUTY");
  console.log("====================================================\n");

  // 0. Pulizia per poter rilanciare il test più volte senza errori di duplicati
  await puliziaPreventiva();

  // --------------------------------------------------------------------------
  // 1. CREAZIONE UTENTI DI PROVA
  // --------------------------------------------------------------------------
  console.log("1️⃣  Creazione Utente di prova...");
  const utente = await prisma.user.create({
    data: {
      Nome: "Mario",
      Cognome: "Rossi",
      Email: "mario.test@routy.it", // <-- Aggiungi questo campo
      DataDiNascita: new Date("2001-06-15"),
      Username: "mario_test_routy",
      PasswordHash: "hash_iniziale_123",
      musei: 0.85,
      monumenti: 0.7,
      natura: 0.4,
      svago: 0.2,
      expTotali: 100,
    },
  });
  console.log("✅ Utente creato:", {
    UserId: utente.UserId,
    Username: utente.Username,
    expTotali: utente.expTotali,
  });

  // --------------------------------------------------------------------------
  // 2. CREAZIONE VIAGGI (1 Completato, 1 InCorso)
  // --------------------------------------------------------------------------
  console.log("\n2️⃣  Creazione Viaggi...");
  const viaggioRoma = await prisma.viaggio.create({
    data: {
      Destinazione: "Roma",
      Paese: "Italia",
      UserId: utente.UserId,
      Latitudine: 41.9028,
      Longitudine: 12.4964,
      StatoViaggio: "Completato",
    },
  });

  const viaggioFirenze = await prisma.viaggio.create({
    data: {
      Destinazione: "Firenze",
      Paese: "Italia",
      UserId: utente.UserId,
      Latitudine: 43.7696,
      Longitudine: 11.2558,
      StatoViaggio: "InCorso",
    },
  });
  console.log(`✅ Creati viaggi: "${viaggioRoma.Destinazione}" (Completato) e "${viaggioFirenze.Destinazione}" (InCorso)`);

  // --------------------------------------------------------------------------
  // 3. CREAZIONE POI (Tutte e 4 le categorie dell'Enum)
  // --------------------------------------------------------------------------
  console.log("\n3️⃣  Creazione Punti di Interesse (POI)...");
  const colosseo = await upsertPOI({
    PoiId: "poi_test_colosseo",
    Nome: "Colosseo",
    Descrizione: "Anfiteatro Flavio nel cuore di Roma",
    Latitudine: 41.8902,
    Longitudine: 12.4922,
    ExpBase: 50,
    Indirizzo: "Piazza del Colosseo, 1, Roma",
    Categoria: "Cultura",
  });

  const villaBorghese = await upsertPOI({
    PoiId: "poi_test_villa_borghese",
    Nome: "Villa Borghese",
    Descrizione: "Parco storico e polmone verde di Roma",
    Latitudine: 41.9129,
    Longitudine: 12.4852,
    ExpBase: 30,
    Indirizzo: "Piazzale Napoleone I, Roma",
    Categoria: "Natura",
  });

  const uffizi = await upsertPOI({
    PoiId: "poi_test_uffizi",
    Nome: "Galleria degli Uffizi",
    Descrizione: "Uno dei musei d'arte più celebri al mondo",
    Latitudine: 43.7678,
    Longitudine: 11.2553,
    ExpBase: 60,
    Indirizzo: "Piazzale degli Uffizi, 6, Firenze",
    Categoria: "Musei",
  });

  const parcoAvventura = await upsertPOI({
    PoiId: "poi_test_parco_avventura",
    Nome: "Parco Divertimenti Urbano",
    Descrizione: "Area ricreativa e attrazioni a Roma",
    Latitudine: 41.885,
    Longitudine: 12.5,
    ExpBase: 25,
    Indirizzo: "Via Celio Vibenna, Roma",
    Categoria: "Svago",
  });

  const tuttiPoi = await getTuttiIPOI();
  console.log(`✅ POI presenti nel DB: ${tuttiPoi.length}`);

  // --------------------------------------------------------------------------
  // 4. ASSOCIAZIONE POI AI VIAGGI (POI_Viaggio)
  // --------------------------------------------------------------------------
  console.log("\n4️⃣  Associazione tappe ai viaggi...");
  const tappaColosseo = await aggiungiPOIAViaggio(viaggioRoma.ViaggioId, colosseo.PoiId);
  await aggiungiPOIAViaggio(viaggioRoma.ViaggioId, villaBorghese.PoiId);
  await aggiungiPOIAViaggio(viaggioFirenze.ViaggioId, uffizi.PoiId);
  // Nota: parcoAvventura resta non assegnato per testare le raccomandazioni!

  const tappeRoma = await getPOIDiUnViaggio(viaggioRoma.ViaggioId);
  console.log(
    "✅ Tappe del viaggio a Roma:",
    tappeRoma.map((t) => `${t.puntoDiInteresse.Nome} (Validato: ${t.Validato})`)
  );

  // --------------------------------------------------------------------------
  // 5. CONVALIDA TAPPA + ACCREDITO XP ATOMICO
  // --------------------------------------------------------------------------
  console.log("\n5️⃣  Test convalidaTappaEAggiornaXP (Colosseo)...");
  const esitoConvalida = await convalidaTappaEAggiornaXP(
    utente.UserId,
    tappaColosseo.POI_ViaggioId
  );
  console.log("✅ Esito convalida:", esitoConvalida);

  // --------------------------------------------------------------------------
  // 6. TEST FUNZIONI UTENTE (Conteggi, Preferenze, XP, Credenziali)
  // --------------------------------------------------------------------------
  console.log("\n6️⃣  Test funzioni Utente...");
  const totViaggi = await numTotaleViaggi(utente.UserId);
  const completati = await numViaggiCompletati(utente.UserId);
  const xpAttuali = await getXPTotali(utente.UserId);
  const poiUtente = await visualizzaPOIUtenteTotali(utente.UserId);

  const percMusei = await getPercentMusei(utente.UserId);
  const percMonumenti = await getPercentMonumenti(utente.UserId);
  const percNatura = await getPercentNatura(utente.UserId);
  const percSvago = await getPercentSvago(utente.UserId);

  console.log(`📊 Viaggi totali: ${totViaggi} (atteso: 2)`);
  console.log(`📊 Viaggi completati: ${completati} (atteso: 1)`);
  console.log(`⭐ XP Totali: ${xpAttuali} (atteso: 150 = 100 iniziali + 50 Colosseo)`);
  console.log(`📍 POI collegati all'utente: ${poiUtente.length} (atteso: 3)`);
  console.log("🎯 Preferenze [0..1]:", {
    musei: percMusei,
    monumenti: percMonumenti,
    natura: percNatura,
    svago: percSvago,
  });

  await aggiornaPassword(utente.UserId, "nuovaPasswordSicura1!");
  const utenteAggiornato = await modificaCredenziali(
    utente.UserId,
    "mario_rossi_updated",
    "passwordDefinitiva2026!"
  );
  console.log(`🔐 Username aggiornato a: "${utenteAggiornato.Username}"`);

  // --------------------------------------------------------------------------
  // 7. TEST FUNZIONI ELABORATE POI (Radar GPS, Raccomandazioni, Statistiche)
  // --------------------------------------------------------------------------
  console.log("\n7️⃣  Test funzioni avanzate POI...");

  // Radar GPS: cerchiamo nel raggio di 5 km dal Colosseo (41.8902, 12.4922)
  const vicini = await getPOIVicini(41.8902, 12.4922, 5);
  console.log(
    "📡 POI entro 5 km dal Colosseo:",
    vicini.map((p) => `${p.Nome} (${p.distanzaKm} km)`)
  );

  // Raccomandazioni profilate: esclude il Colosseo già validato e ordina per affinità
  const consigliati = await consigliaPOIPerUtente(utente.UserId, {
    latUtente: 41.8902,
    lonUtente: 12.4922,
  });
  console.log(
    "💡 POI consigliati in base ai gusti dell'utente:",
    consigliati.map((p) => `${p.Nome} [${p.Categoria}] -> affinità: ${p.affinita}`)
  );

  // Statistiche POI dell'utente
  const stats = await getStatistichePOIUtente(utente.UserId);
  console.log("📈 Statistiche POI utente:", stats);

  // --------------------------------------------------------------------------
  // 8. TEST ELIMINAZIONE UTENTE (su un secondo utente temporaneo)
  // --------------------------------------------------------------------------
  console.log("\n8️⃣  Test eliminaUtente...");
  const tempUser = await prisma.user.create({
    data: {
      Nome: "Temp",
      Cognome: "Delete",
      Email: "temp.delete@routy.it", // <-- Aggiungi questo campo
      DataDiNascita: new Date("1999-01-01"),
      Username: "utente_temp_delete",
      PasswordHash: "temp",
      musei: 0.25,
      monumenti: 0.25,
      natura: 0.25,
      svago: 0.25,
      expTotali: 0,
    },
  });
  await eliminaUtente(tempUser.UserId);
  console.log(`🗑️  Utente temporaneo (ID ${tempUser.UserId}) eliminato correttamente.`);

  console.log("\n====================================================");
  console.log("🎉 TUTTI I TEST COMPLETATI CON SUCCESSO!");
  console.log("====================================================");
}

runTests()
  .catch((err) => {
    console.error("\n❌ ERRORE DURANTE IL TEST:", err);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });