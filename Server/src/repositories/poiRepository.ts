import { prisma } from '../db.ts';
import { Categoria, StatoViaggio } from '../generated/prisma/client.ts';
import { GoogleMapsData } from '../types/GoogleMapsData.ts';
import { CreaItinerarioRequest } from '../types/CreaItinerarioRequest.ts';
import { CreaItinerarioResponse } from '../types/CreaItinerarioResponse.ts';
import { randomInt } from 'crypto';
import { mapSatoViaggioToClientCategoriaViaggio } from '../api/viaggiController.ts';


export interface CreaPOIData {
  PoiId: string; // Obbligatorio perché non ha @default in schema.prisma
  Nome: string;
  Descrizione: string;
  Longitudine: number;
  Latitudine: number;
  Indirizzo: string;
  Categoria: Categoria;
}

// Funzione di supporto per calcolare la distanza in km tra due coordinate GPS (Haversine)
export function calcolaDistanzaKm(
  lat1: number,
  lon1: number,
  lat2: number,
  lon2: number
): number {
  const R = 6371;
  const dLat = ((lat2 - lat1) * Math.PI) / 180;
  const dLon = ((lon2 - lon1) * Math.PI) / 180;
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos((lat1 * Math.PI) / 180) *
      Math.cos((lat2 * Math.PI) / 180) *
      Math.sin(dLon / 2) *
      Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return R * c;
}

// ============================================================================
// 1. FUNZIONI BASE (CRUD PuntoDiInteresse & Gestione Tappe in Poi_Viaggio)
// ============================================================================

// Crea un nuovo Punto di Interesse nel database (PoiId è String)
export async function creaPOI(dati: CreaPOIData) {
  return await prisma.puntoDiInteresse.create({
    data: dati,
  });
}

// Crea il POI se non esiste già nel DB (utile quando importi luoghi da OSM/API esterne)
export async function upsertPOI(dati: CreaPOIData) {
  const { PoiId, ...campiAggiornabili } = dati;
  return await prisma.puntoDiInteresse.upsert({
    where: { PoiId },
    update: campiAggiornabili,
    create: dati,
  });
}

// Recupera un singolo POI tramite PoiId (String)
export async function getPOIById(poiId: string) {
  return await prisma.puntoDiInteresse.findUnique({
    where: { PoiId: poiId },
  });
}

// Recupera tutti i POI (con filtro opzionale per Categoria)
export async function getTuttiIPOI(categoria?: Categoria) {
  return await prisma.puntoDiInteresse.findMany({
    where: categoria ? { Categoria: categoria } : undefined,
    orderBy: { Nome: "asc" },
  });
}

// Aggiorna i dati di un POI esistente
export async function aggiornaPOI(
  poiId: string,
  dati: Partial<Omit<CreaPOIData, "PoiId">>
) {
  return await prisma.puntoDiInteresse.update({
    where: { PoiId: poiId },
    data: dati,
  });
}

// Elimina un POI dal database
export async function eliminaPOI(poiId: string) {
  return await prisma.puntoDiInteresse.delete({
    where: { PoiId: poiId },
  });
}

// Aggiunge un POI come tappa di un viaggio (Validato parte a false di default)
export async function aggiungiPOIAViaggio(viaggioId: number, poiId: string) {
  return await prisma.poi_Viaggio.create({
    data: {
      ViaggioId: viaggioId,
      PoiId: poiId,
    },
  });
}

// Rimuove una tappa tramite la sua PK Poi_ViaggioId
export async function rimuoviTappaById(poiId: string, viaggioId: number) {
  return await prisma.poi_Viaggio.delete({
    where: { PoiId_ViaggioId :
      {PoiId : poiId,
      ViaggioId : viaggioId}
    }
  });
}

// Rimuove un POI da un viaggio tramite coppia (ViaggioId, PoiId)
export async function rimuoviPOIDaViaggio(viaggioId: number, poiId: string) {
  return await prisma.poi_Viaggio.deleteMany({
    where: {
      ViaggioId: viaggioId,
      PoiId: poiId,
    },
  });
}

// Restituisce tutte le tappe (POI) di un viaggio con il relativo stato Validato
export async function getPOIDiUnViaggio(viaggioId: number) {
  return await prisma.poi_Viaggio.findMany({
    where: { ViaggioId: viaggioId },
    include: {
      PuntoDiInteresse: true,
    },
  });
}

// ============================================================================
// 2. FUNZIONI ELABORATE (Gamification, Radar GPS & Raccomandazioni Profilate)
// ============================================================================

/**
 * Convalida una tappa (usando Poi_ViaggioId) e accredita gli ExpBase all'utente
 * in un'unica transazione atomica.
 */
export async function convalidaTappaEAggiornaXP(
  userId: number,
  poiId: string,
  viaggioId: number
) {
  return await prisma.$transaction(async (tx) => {

    const tappa = await tx.poi_Viaggio.update({
      where: { PoiId_ViaggioId: {
        PoiId: poiId,
        ViaggioId: viaggioId
      } },
      data: { Validato: true },
      include : {PuntoDiInteresse : true}
    });

    if (!tappa)
      throw Error("Tappa non trovata")

    const puntiGuadagnati = tappa.Exp
    const utenteAggiornato = await tx.user.update({
      where: { UserId: userId },
      data: {
        expTotali: { increment: puntiGuadagnati },
      },
      select: {
        UserId: true,
        Username: true,
        expTotali: true,
      },
    });

    if (!utenteAggiornato)
      throw Error("Non siamo riusciti ad aggiornare l'xp dell'utente")

    // aggiungiamo un controllo sul viaggio: se il viaggio ha tutte le tappe convalidate viene spostato automaticamente in cronologia
    const poiNonValidati = await tx.poi_Viaggio.findMany({
      where: {
        ViaggioId: viaggioId,
        Validato: false
      }
    })

    console.log("Poi non validati: " + poiNonValidati.length)

    if (poiNonValidati.length == 0)
    {
      console.log("Viaggio cronologizzato")
      await tx.viaggio.update({
        where: { ViaggioId : viaggioId },
        data: {StatoViaggio: "COMPLETATO"}
      })
    }
    return {
      poiValidato: tappa.PuntoDiInteresse.Nome,
      xpGuadagnati: puntiGuadagnati,
      nuoviXpTotali: utenteAggiornato.expTotali,
    };
  });
}

/**
 * Radar di prossimità GPS: trova i POI entro un raggio in km dalle coordinate
 * dell'utente e li ordina dal più vicino al più lontano.
 */
export async function getPOIVicini(
  latUtente: number,
  lonUtente: number,
  raggioKm: number = 5,
  categoria?: Categoria
) {
  const deltaGradi = raggioKm / 111;

  const candidati = await prisma.puntoDiInteresse.findMany({
    where: {
      ...(categoria ? { Categoria: categoria } : {}),
      Latitudine: {
        gte: latUtente - deltaGradi,
        lte: latUtente + deltaGradi,
      },
      Longitudine: {
        gte: lonUtente - deltaGradi,
        lte: lonUtente + deltaGradi,
      },
    },
  });

  return candidati
    .map((poi) => ({
      ...poi,
      distanzaKm: Number(
        calcolaDistanzaKm(
          latUtente,
          lonUtente,
          poi.Latitudine,
          poi.Longitudine
        ).toFixed(2)
      ),
    }))
    .filter((poi) => poi.distanzaKm <= raggioKm)
    .sort((a, b) => a.distanzaKm - b.distanzaKm);
}

/**
 * Motore di raccomandazione personalizzato:
 * - Usa le preferenze [0, 1] di User (musei, svago, monumenti, natura)
 * - Esclude i PoiId (String) già convalidati dall'utente in passato
 * - Ordina per affinità con i gusti dell'utente e vicinanza GPS
 */
export async function consigliaPOIPerUtente(
  userId: number,
  opzioni?: { latUtente?: number; lonUtente?: number; limite?: number }
) {
  const utente = await prisma.user.findUnique({
    where: { UserId: userId },
    select: {
      musei: true,
      svago: true,
      monumenti: true,
      natura: true,
    },
  });

  if (!utente) {
    throw new Error("Utente non trovato.");
  }

  const tappeConvalidate = await prisma.poi_Viaggio.findMany({
    where: {
      Validato: true,
      viaggio: { UserId: userId },
    },
    select: { PoiId: true },
  });

  const idsGiaVisitati: string[] = tappeConvalidate.map((t) => t.PoiId);
  // PER FRANCESCO: Ricordati, non abbiamo tutti i punti di interesse sul database, sarebbe uno
  // spreco, con un singolo utente la seguente chiamata a prisma restituirebbe sempre un array vuoto,
  // piuttosto andrebbe usata la chiamata a searchNearby (o searchText, che ora non abbiamo)
  const poiDisponibili = await prisma.puntoDiInteresse.findMany({
    where: {
      PoiId: { notIn: idsGiaVisitati },
      // andrebbe limitata (non è saggio estrarre quasi tutto il db con una query)
    },
  });

  const pesiCategoria: Record<Categoria, number> = {
    Musei: utente.musei,
    Svago: utente.svago,
    Monumenti: utente.monumenti,
    Natura: utente.natura,
  };

  const consigliati = poiDisponibili
    .map((poi) => {
      const affinita = pesiCategoria[poi.Categoria] ?? 0;
      const distanzaKm =
        opzioni?.latUtente !== undefined && opzioni?.lonUtente !== undefined
          ? Number(
              calcolaDistanzaKm(
                opzioni.latUtente,
                opzioni.lonUtente,
                poi.Latitudine,
                poi.Longitudine
              ).toFixed(2)
            )
          : null;

      return {
        ...poi,
        affinita,
        distanzaKm,
      };
    })// quest'algoritmo rischia di far ritornare solo il tipo più predominante
    .sort((a, b) => {
      if (b.affinita !== a.affinita) return b.affinita - a.affinita;
      if (a.distanzaKm !== null && b.distanzaKm !== null) {
        return a.distanzaKm - b.distanzaKm;
      }
      return 0;
    });

  return consigliati.slice(0, opzioni?.limite ?? 10);
}

/**
 * Riepilogo statistico dei POI dell'utente (tappe validate, da completare, XP e suddivisione per Categoria).
 */
export async function getStatistichePOIUtente(userId: number) {

  const tappe = await prisma.poi_Viaggio.findMany({
    where: {
      Viaggio: { UserId: userId },
    },
    include: {
      PuntoDiInteresse: {
        select: { Categoria: true, ExpBase: true },
      },
    },
  });

  const perCategoria: Record<Categoria, number> = {
    Musei: 0,
    Svago: 0,
    Monumenti: 0,
    Natura: 0,
  };

  let validate = 0;
  let daValidare = 0;
  let xpDaPOI = 0;

  for (const t of tappe) {
    if (t.Validato) {
      validate++;
      xpDaPOI += t.PuntoDiInteresse.ExpBase;
      perCategoria[t.PuntoDiInteresse.Categoria]++;
    } else {
      daValidare++;
    }
  }

  return {
    totaleTappeAssegnate: tappe.length,
    tappeValidate: validate,
    tappeDaCompletare: daValidare,
    xpGuadagnatiDaPOI: xpDaPOI,
    validatePerCategoria: perCategoria,
  };
}

/**
 * Scrive i dati richiesti a database, e formatta una risposta come richiesto dal client
 * @param userId userId
 * @param request corpo della richiesta
 * @param data dati elaborati di google maps
 * @returns la risposta di inizializzazione del viaggio
 */
export async function inizializzaViaggio(userId : number, request: CreaItinerarioRequest, data: GoogleMapsData[])
{

  return await prisma.$transaction(async (tx) => {
    if (request.paese == null)
      "Italia"
    
    const utente = await tx.user.findFirst({
      where: { UserId: userId },
    });

    const viaggio = await tx.viaggio.create({
      data: {
        Destinazione: request.destinazione,
        Paese: request.paese,
        UserId: userId,
        Longitudine: request.longitudine,
        Latitudine: request.latitudine,
        StatoViaggio: StatoViaggio.IN_CORSO
      }
    })

    if (!viaggio)
      throw new Error("Non siamo riusciti a creare un viaggio")

    const poiClient: {
      id: string,
      nome: string,
      categoria: Categoria,
      descrizione: string, // purtroppo maps non mi da la descrizione
      indirizzo: string,
      latitudine: number,
      longitudine: number,
      convalidato: boolean,
      expPremio: number
    }[]  = []
    for (let i = 0; i < data.length; i++)
    {
      const currentPlaceData = data[i]
      const categoria = currentPlaceData.category

      const poiData: CreaPOIData = {
        PoiId: currentPlaceData.id,
        Nome: currentPlaceData.displayName.text,
        Descrizione: currentPlaceData.displayName.text, // idk maps non mi restituisce la descrizione anche se specificato
        Longitudine: currentPlaceData.location.longitude,
        Latitudine: currentPlaceData.location.latitude,
        Indirizzo: currentPlaceData.formattedAddress,
        Categoria: categoria,
      }

      const poi = await tx.puntoDiInteresse.upsert({
        where: {
          PoiId: poiData.PoiId
        },
        create: poiData,
        update: poiData,
      });

      if (!poi)
        throw new Error("Non siamo riusciti a creare un poi")

      // calcolo Exp
      let puntiGuadagnati = 50
      const musei = utente?.musei
      const monumenti = utente?.monumenti
      const natura = utente?.natura
      const svago = utente?.svago

      if (musei && monumenti && natura && svago)
      {
        let base = 0
        switch (poi.Categoria)
        {
          case "Monumenti":
            base = monumenti
            break;
          case "Svago":
            base = svago
            break;
          case "Natura":
            base = natura
            break;
          case "Musei":
            base = musei
            break;
        }
        const min = 0.7;
        const max = 1.3;
        const rndm = Math.random() * (max - min) + min;
        puntiGuadagnati = Math.floor((30 + (0.8 * base * 100)) * rndm)
      }

      // salvataggio poi_viaggio a db
      const poi_viaggio = await tx.poi_Viaggio.create({
        data: {
          PoiId: poi.PoiId,
          ViaggioId: viaggio.ViaggioId,
          Exp : puntiGuadagnati
        }
      })

      if (!poi_viaggio)
        throw new Error("Non siamo riusciti a creare un poi_viaggio")

      // aggiungiamo il POI del db alla risposta al client
      poiClient.push(
         {
          id: poi.PoiId,
          nome: poi.Nome,
          categoria: poi.Categoria,
          descrizione: poi.Nome, // purtroppo maps non mi da la descrizione
          indirizzo: poi.Indirizzo,
          latitudine: poi.Latitudine,
          longitudine: poi.Longitudine,
          convalidato: poi_viaggio.Validato,
          expPremio: poi_viaggio.Exp
        })
    }

    // adesso calcoliamo e ritorniamo la risposta
    

    console.log("Punti Di interesse:")
    console.log(poiClient)

      let response: CreaItinerarioResponse = {
      viaggio: {
        id: viaggio.ViaggioId,
        destinazione: viaggio.Destinazione,
        paese: viaggio.Paese,
        categoria: mapSatoViaggioToClientCategoriaViaggio(viaggio.StatoViaggio),
        tappePreviste: data.length,
        latitudine: viaggio.Latitudine,
        longitudine: viaggio.Longitudine,
        puntiDiInteresse: poiClient

      }
    }
    return response
  })
}