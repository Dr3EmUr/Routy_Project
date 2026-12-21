import { randomUUID } from "crypto";
import express from "express";
import { authenticateToken } from "./auth.ts";
import { prisma } from "./db.ts";
import { getServerPort } from "./env.ts";
import { authRouter } from "./api/authController.ts";
import { viaggiRouter } from "./api/viaggiController.ts";
import { Categoria, StatoViaggio } from "./generated/prisma/client.ts";
import type { Prisma } from "./generated/prisma/client.ts";

const app = express();
const port = getServerPort();

app.use(express.json());
app.use("/auth", authRouter);
app.use("/viaggi", viaggiRouter);

function isCategoria(value: unknown): value is Categoria {
  return (
    typeof value === "string" &&
    (Object.values(Categoria) as string[]).includes(value)
  );
}

function mapPoiToClient(tappa: any, index: number) {
  const poi = tappa.PuntoDiInteresse;
  return {
    id: poi.PoiId,
    ordine: index + 1,
    nome: poi.Nome,
    categoria: poi.Categoria,
    descrizione: poi.Descrizione ?? "",
    indirizzo: poi.Indirizzo,
    latitudine: poi.Latitudine,
    longitudine: poi.Longitudine,
    durataStimataMinuti: 45,
    convalidato: Boolean(tappa.Validato),
    expPremio: Math.round(tappa.Exp),
  };
}

function mapViaggioToClient(viaggio: any) {
  const tappe = Array.isArray(viaggio.PoiViaggi) ? viaggio.PoiViaggi : [];
  return {
    id: viaggio.ViaggioId,
    destinazione: viaggio.Destinazione,
    paese: viaggio.Paese,
    periodo: "", // non presente in schema.prisma
    // categoria: non presente in schema.prisma (allinea con enum CategoriaViaggio sul client)
    tappePreviste: tappe.length,
    placeId: null, // non presente in schema.prisma
    latitudine: viaggio.Latitudine,
    longitudine: viaggio.Longitudine,
    puntiInteresse: tappe.map((t: any, idx: number) => mapPoiToClient(t, idx)),
  };
}

// Aggiorna i pesi/preferenze dell'archetipo dell'utente (valori tra 0 e 1)
app.post("/ModificaArchetipo", authenticateToken, async (req, res) => {
  const userId = req.user?.userId;
  if (userId == null) {
    res.status(401).json({ error: "Utente non autenticato" });
    return;
  }

  const { musei, svago, monumenti, natura } = req.body ?? {};
  const valori = { musei, svago, monumenti, natura };

  for (const [chiave, valore] of Object.entries(valori)) {
    if (
      typeof valore !== "number" ||
      !Number.isFinite(valore) ||
      valore < 0 ||
      valore > 1
    ) {
      res.status(400).json({
        error: `Il campo '${chiave}' deve essere un numero compreso tra 0 e 1`,
      });
      return;
    }
  }

  try {
    const utenteAggiornato = await prisma.user.update({
      where: { UserId: userId },
      data: { musei, svago, monumenti, natura },
      select: {
        UserId: true,
        Username: true,
        musei: true,
        svago: true,
        monumenti: true,
        natura: true,
      },
    });

    res.status(200).json(utenteAggiornato);
  } catch (error) {
    console.error("Errore in /ModificaArchetipo:", error);
    res
      .status(500)
      .json({ error: "Errore interno durante l'aggiornamento dell'archetipo" });
  }
});

// Restituisce tutti i viaggi dell'utente con i relativi Punti di Interesse
app.get("/getViaggiByUtente", authenticateToken, async (req, res) => {
  const userId = req.user?.userId;
  if (userId == null) {
    res.status(401).json({ error: "Utente non autenticato" });
    return;
  }

  try {
    const viaggi = await prisma.viaggio.findMany({
      where: { UserId: userId },
      include: {
        PoiViaggi: {
          include: {
            PuntoDiInteresse: true,
          },
        },
      },
    });

    res.status(200).json(viaggi.map(mapViaggioToClient));
  } catch (error) {
    console.error("Errore in /getViaggiByUtente:", error);
    res.status(500).json({ error: "Errore interno nel recupero dei viaggi" });
  }
});

// Dettaglio di un singolo viaggio dell'utente
app.get("/getViaggio/:viaggioId", authenticateToken, async (req, res) => {
  const userId = req.user?.userId;
  if (userId == null) {
    res.status(401).json({ error: "Utente non autenticato" });
    return;
  }

  const viaggioId = Number(req.params.viaggioId);
  if (!Number.isInteger(viaggioId) || viaggioId <= 0) {
    res.status(400).json({ error: "viaggioId non valido" });
    return;
  }

  try {
    const viaggio = await prisma.viaggio.findFirst({
      where: { ViaggioId: viaggioId, UserId: userId },
      include: {
        PoiViaggi: {
          include: {
            PuntoDiInteresse: true,
          },
        },
      },
    });

    if (!viaggio) {
      res.status(404).json({ error: "Viaggio non trovato" });
      return;
    }

    res.status(200).json(mapViaggioToClient(viaggio));
  } catch (error) {
    console.error("Errore in /getViaggio:", error);
    res.status(500).json({ error: "Errore interno nel recupero del viaggio" });
  }
});

// Crea un nuovo viaggio (opzionalmente con lista iniziale di puntiInteresse)
app.post("/creaViaggio", authenticateToken, async (req, res) => {
  const userId = req.user?.userId;
  if (userId == null) {
    res.status(401).json({ error: "Utente non autenticato" });
    return;
  }

  const {
    destinazione,
    paese,
    latitudine,
    longitudine,
    puntiInteresse = [],
  } = req.body ?? {};

  if (
    typeof destinazione !== "string" ||
    !destinazione.trim() ||
    typeof paese !== "string" ||
    !paese.trim() ||
    typeof latitudine !== "number" ||
    !Number.isFinite(latitudine) ||
    typeof longitudine !== "number" ||
    !Number.isFinite(longitudine)
  ) {
    res.status(400).json({
      error: "destinazione, paese, latitudine e longitudine sono obbligatori",
    });
    return;
  }

  if (!Array.isArray(puntiInteresse)) {
    res.status(400).json({ error: "puntiInteresse deve essere un array" });
    return;
  }

  const poiValidati: Array<{
    PoiId: string;
    Nome: string;
    Descrizione: string | null;
    Indirizzo: string;
    Latitudine: number;
    Longitudine: number;
    Categoria: Categoria;
    Exp: number;
  }> = [];

  for (const p of puntiInteresse) {
    if (
      typeof p?.nome !== "string" ||
      !p.nome.trim() ||
      !isCategoria(p.categoria) ||
      typeof p.latitudine !== "number" ||
      !Number.isFinite(p.latitudine) ||
      typeof p.longitudine !== "number" ||
      !Number.isFinite(p.longitudine)
    ) {
      res.status(400).json({
        error:
          "Ogni POI richiede nome, categoria valida (Musei/Svago/Monumenti/Natura), latitudine e longitudine",
      });
      return;
    }

    poiValidati.push({
      PoiId:
        typeof p.id === "string" && p.id.trim() !== ""
          ? p.id.trim()
          : randomUUID(),
      Nome: p.nome.trim(),
      Descrizione: typeof p.descrizione === "string" ? p.descrizione : null,
      Indirizzo: typeof p.indirizzo === "string" ? p.indirizzo : "",
      Latitudine: p.latitudine,
      Longitudine: p.longitudine,
      Categoria: p.categoria,
      Exp:
        typeof p.expPremio === "number" && Number.isFinite(p.expPremio)
          ? p.expPremio
          : 10,
    });
  }

  try {
    const nuovoViaggio = await prisma.$transaction(
      async (tx: Prisma.TransactionClient) => {
        const viaggioCreato = await tx.viaggio.create({
          data: {
            UserId: userId,
            Destinazione: destinazione.trim(),
            Paese: paese.trim(),
            Latitudine: latitudine,
            Longitudine: longitudine,
            StatoViaggio: StatoViaggio.InCorso,
          },
        });

        for (const p of poiValidati) {
          const poiCreato = await tx.puntoDiInteresse.upsert({
            where: { PoiId: p.PoiId },
            update: {
              Nome: p.Nome,
              Descrizione: p.Descrizione,
              Indirizzo: p.Indirizzo,
              Latitudine: p.Latitudine,
              Longitudine: p.Longitudine,
              Categoria: p.Categoria,
            },
            create: {
              PoiId: p.PoiId,
              Nome: p.Nome,
              Descrizione: p.Descrizione,
              Indirizzo: p.Indirizzo,
              Latitudine: p.Latitudine,
              Longitudine: p.Longitudine,
              Categoria: p.Categoria,
            },
          });

          await tx.poi_Viaggio.create({
            data: {
              ViaggioId: viaggioCreato.ViaggioId,
              PoiId: poiCreato.PoiId,
              Validato: false,
              Exp: p.Exp,
            },
          });
        }

        return tx.viaggio.findUnique({
          where: { ViaggioId: viaggioCreato.ViaggioId },
          include: {
            PoiViaggi: {
              include: {
                PuntoDiInteresse: true,
              },
            },
          },
        });
      }
    );

    if (!nuovoViaggio) {
      res
        .status(500)
        .json({ error: "Errore nel recupero del viaggio appena creato" });
      return;
    }

    res.status(201).json(mapViaggioToClient(nuovoViaggio));
  } catch (error) {
    console.error("Errore in /creaViaggio:", error);
    res
      .status(500)
      .json({ error: "Errore interno nella creazione del viaggio" });
  }
});

// Aggiunge un Punto di Interesse a un viaggio esistente dell'utente
app.post(
  "/viaggi/:viaggioId/aggiungiPoi",
  authenticateToken,
  async (req, res) => {
    const userId = req.user?.userId;
    if (userId == null) {
      res.status(401).json({ error: "Utente non autenticato" });
      return;
    }

    const viaggioId = Number(req.params.viaggioId);
    if (!Number.isInteger(viaggioId) || viaggioId <= 0) {
      res.status(400).json({ error: "viaggioId non valido" });
      return;
    }

    const {
      poiId,
      nome,
      categoria,
      descrizione,
      indirizzo,
      latitudine,
      longitudine,
      expPremio,
    } = req.body ?? {};

    try {
      const viaggio = await prisma.viaggio.findFirst({
        where: { ViaggioId: viaggioId, UserId: userId },
      });
      if (!viaggio) {
        res.status(404).json({ error: "Viaggio non trovato per questo utente" });
        return;
      }

      let idPoiDaCollegare: string;
      if (typeof poiId === "string" && poiId.trim() !== "") {
        idPoiDaCollegare = poiId.trim();
      } else {
        if (
          typeof nome !== "string" ||
          !nome.trim() ||
          !isCategoria(categoria) ||
          typeof latitudine !== "number" ||
          !Number.isFinite(latitudine) ||
          typeof longitudine !== "number" ||
          !Number.isFinite(longitudine)
        ) {
          res.status(400).json({
            error:
              "Fornisci poiId oppure nome, categoria valida (Musei/Svago/Monumenti/Natura), latitudine e longitudine",
          });
          return;
        }

        const nuovoPoi = await prisma.puntoDiInteresse.create({
          data: {
            PoiId: randomUUID(),
            Nome: nome.trim(),
            Categoria: categoria,
            Descrizione: typeof descrizione === "string" ? descrizione : null,
            Indirizzo: typeof indirizzo === "string" ? indirizzo : "",
            Latitudine: latitudine,
            Longitudine: longitudine,
          },
        });
        idPoiDaCollegare = nuovoPoi.PoiId;
      }

      const tappa = await prisma.poi_Viaggio.create({
        data: {
          ViaggioId: viaggioId,
          PoiId: idPoiDaCollegare,
          Validato: false,
          Exp:
            typeof expPremio === "number" && Number.isFinite(expPremio)
              ? expPremio
              : 10,
        },
        include: {
          PuntoDiInteresse: true,
        },
      });

      res.status(201).json(mapPoiToClient(tappa, 0));
    } catch (error) {
      console.error("Errore in /viaggi/:viaggioId/aggiungiPoi:", error);
      res.status(500).json({ error: "Errore interno nell'aggiunta del POI" });
    }
  }
);

// Convalida una tappa (imposta Validato = true e accredita expTotali in transazione)
app.post("/convalidaTappa", authenticateToken, async (req, res) => {
  const userId = req.user?.userId;
  if (userId == null) {
    res.status(401).json({ error: "Utente non autenticato" });
    return;
  }

  const { viaggioId: rawViaggioId, poiId: rawPoiId } = req.body ?? {};
  const viaggioId = Number(rawViaggioId);
  const poiId = typeof rawPoiId === "string" ? rawPoiId.trim() : "";

  if (!Number.isInteger(viaggioId) || viaggioId <= 0 || !poiId) {
    res
      .status(400)
      .json({ error: "viaggioId (intero) e poiId (stringa) sono obbligatori" });
    return;
  }

  try {
    const risultato = await prisma.$transaction(
      async (tx: Prisma.TransactionClient) => {
        const tappa = await tx.poi_Viaggio.findUnique({
          where: { PoiId_ViaggioId: { PoiId: poiId, ViaggioId: viaggioId } },
          include: {
            PuntoDiInteresse: true,
            Viaggio: { select: { UserId: true } },
          },
        });

        if (!tappa || tappa.Viaggio.UserId !== userId) {
          throw new Error("Tappa non trovata per questo utente");
        }
        if (tappa.Validato) {
          throw new Error("Questa tappa è già stata convalidata");
        }

        await tx.poi_Viaggio.update({
          where: { PoiId_ViaggioId: { PoiId: poiId, ViaggioId: viaggioId } },
          data: { Validato: true },
        });

        const utenteAggiornato = await tx.user.update({
          where: { UserId: userId },
          data: { expTotali: { increment: tappa.Exp } },
          select: { expTotali: true },
        });

        return {
          poiValidato: tappa.PuntoDiInteresse.Nome,
          xpGuadagnati: tappa.Exp,
          nuoviXpTotali: utenteAggiornato.expTotali,
        };
      }
    );

    res.status(200).json(risultato);
  } catch (error) {
    const msg = error instanceof Error ? error.message : "";
    if (msg.includes("non trovata")) {
      res.status(404).json({ error: msg });
      return;
    }
    if (msg.includes("già stata convalidata")) {
      res.status(409).json({ error: msg });
      return;
    }
    console.error("Errore in /convalidaTappa:", error);
    res
      .status(500)
      .json({ error: "Errore interno nella convalida della tappa" });
  }
});

// Rimuove un POI da un viaggio dell'utente
app.delete(
  "/viaggi/:viaggioId/poi/:poiId",
  authenticateToken,
  async (req, res) => {
    const userId = req.user?.userId;
    if (userId == null) {
      res.status(401).json({ error: "Utente non autenticato" });
      return;
    }

    const viaggioId = Number(req.params.viaggioId);
    const poiId =
      typeof req.params.poiId === "string" ? req.params.poiId.trim() : "";

    if (!Number.isInteger(viaggioId) || viaggioId <= 0 || !poiId) {
      res.status(400).json({ error: "viaggioId o poiId non validi" });
      return;
    }

    try {
      const viaggio = await prisma.viaggio.findFirst({
        where: { ViaggioId: viaggioId, UserId: userId },
      });
      if (!viaggio) {
        res.status(404).json({ error: "Viaggio non trovato per questo utente" });
        return;
      }

      await prisma.poi_Viaggio.deleteMany({
        where: { ViaggioId: viaggioId, PoiId: poiId },
      });
      res.status(200).json({ success: true });
    } catch (error) {
      console.error("Errore in DELETE /viaggi/:viaggioId/poi/:poiId:", error);
      res.status(500).json({ error: "Errore interno nella rimozione del POI" });
    }
  }
);

// Elimina un viaggio dell'utente
app.delete("/eliminaViaggio/:viaggioId", authenticateToken, async (req, res) => {
  const userId = req.user?.userId;
  if (userId == null) {
    res.status(401).json({ error: "Utente non autenticato" });
    return;
  }

  const viaggioId = Number(req.params.viaggioId);
  if (!Number.isInteger(viaggioId) || viaggioId <= 0) {
    res.status(400).json({ error: "viaggioId non valido" });
    return;
  }

  try {
    const risultato = await prisma.viaggio.deleteMany({
      where: { ViaggioId: viaggioId, UserId: userId },
    });

    if (risultato.count === 0) {
      res.status(404).json({ error: "Viaggio non trovato per questo utente" });
      return;
    }

    res.status(200).json({ success: true });
  } catch (error) {
    console.error("Errore in /eliminaViaggio:", error);
    res
      .status(500)
      .json({ error: "Errore interno nell'eliminazione del viaggio" });
  }
});

app.listen(port, (err) => {
  if (err) {
    console.warn(err.message);
  } else {
    console.log(`Server listening at http://localhost:${port}`);
  }
});