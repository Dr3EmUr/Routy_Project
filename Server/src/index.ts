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