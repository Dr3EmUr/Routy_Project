import { Router } from "express";
import { authenticateToken } from "../auth.ts";
import { prisma } from "../db.ts";
import { Categoria, StatoViaggio, Viaggio } from "../generated/prisma/client.ts";
import { BatchPayload } from "../generated/prisma/internal/prismaNamespace.ts";
import { CreaItinerarioRequest } from "../types/CreaItinerarioRequest.ts";

export const viaggiRouter = Router()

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

export function mapSatoViaggioToClientCategoriaViaggio(statoViaggio : StatoViaggio)
{
    switch (statoViaggio)
    {
        case "IN_CORSO": return "IN_CORSO"
        case "SOSPESO": return "CRONOLOGIA"
        case "COMPLETATO": return "CRONOLOGIA"
        case "LISTA_DESIDERI": return "LISTA_DESIDERI"
        default: return "IN_CORSO"
    }
}

function mapViaggioToClient(viaggio: any) {
  const tappe = Array.isArray(viaggio.PoiViaggi) ? viaggio.PoiViaggi : [];
  return {
    id: viaggio.ViaggioId,
    destinazione: viaggio.Destinazione,
    paese: viaggio.Paese,
    categoria: mapSatoViaggioToClientCategoriaViaggio(viaggio.StatoViaggio),
    tappePreviste: tappe.length,
    placeId: viaggio.PoiId,
    latitudine: viaggio.Latitudine,
    longitudine: viaggio.Longitudine,
    puntiDiInteresse: tappe.map((t: any, idx: number) => mapPoiToClient(t, idx)),
    numTappeListaDesideri: viaggio.NumTappeListaDesideri
  };
}

// Restituisce tutti i viaggi dell'utente con i relativi Punti di Interesse
viaggiRouter.get("/getViaggiByUtente", authenticateToken, async (req, res) => {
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
viaggiRouter.get("/getViaggio/:viaggioId", authenticateToken, async (req, res) => {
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
viaggiRouter.delete(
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
viaggiRouter.delete("/eliminaViaggio/:viaggioId", authenticateToken, async (req, res) => {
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

  const viaggioConPoiConvalidati = await prisma.viaggio.findFirst({
    where: {
      ViaggioId: viaggioId,
      PoiViaggi: {
        some: {
          Validato : true
      }}
    },
    include: { PoiViaggi: true }
  })

  try {

    let risultato : BatchPayload
    if (viaggioConPoiConvalidati)
    {
        risultato = await prisma.viaggio.updateMany({
        where: { ViaggioId: viaggioId, UserId: userId },
        data : {StatoViaggio: StatoViaggio.SOSPESO}
      });
    }
    else
    {
      risultato = await prisma.viaggio.deleteMany({
        where : {ViaggioId: viaggioId, UserId: userId}
      })
    }
    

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

viaggiRouter.post("/creaViaggioListaDesideri", authenticateToken ,async (req, res) => {
  const reqBody: CreaItinerarioRequest = req.body
  const reqUser = req.user
    if (!reqUser)
    return res.status(401).send("Non sei autenticato correttamente")

  if (
    reqBody.destinazione == null ||
    reqBody.latitudine == null ||
    reqBody.longitudine == null ||
    reqBody.paese == null
  )
    return res.status(400).send("I dati inseriti non erano validi")
  
  const result = await prisma.viaggio.create({
    data: {
      Destinazione: reqBody.destinazione,
      Paese: reqBody.paese,
      Longitudine: reqBody.longitudine,
      Latitudine: reqBody.latitudine,
      UserId : reqUser.userId,
      StatoViaggio: StatoViaggio.LISTA_DESIDERI,
      NumTappeListaDesideri : reqBody.numeroLuoghi
    }
  })

  if (result == null)
    return res.status(500).send("C'è stato un errore nel salvare il viaggio")

  return res.send(result.ViaggioId)
})