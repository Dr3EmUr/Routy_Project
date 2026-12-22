import { response, Router } from "express";
import multer from "multer";
import { ValidazioneAiRequest } from "../types/ValidazioneAiRequest.ts";
import fs from "node:fs"
import { SearchNearby, sendGeminiImage } from "../externalServices.ts";
import { GoogleGenAIInteraction } from "@google/genai";
import { prisma } from "../db.ts";
import { authenticateToken } from "../auth.ts";
import { ValidazioneAiResponse } from "../types/ValidazioneAiResponse.ts";
import { CreaItinerarioRequest } from "../types/CreaItinerarioRequest.ts";
import { calcolaDistanzaKm, convalidaTappaEAggiornaXP, inizializzaViaggio } from "../repositories/poiRepository.ts";
import { getUtenteById, numTotaleViaggi } from "../repositories/utenteRepository.ts";
import { Categoria, User } from "../generated/prisma/client.ts";
import { calculateNumPlacesByCategory } from "../logic/calculateNumPlacesByCategory.ts";
import { GoogleMapsData } from "../types/GoogleMapsData.ts";

const storage = multer.diskStorage({
    destination(req, file, callback) {
        callback(null,"./uploads")
    },
})

const upload = multer({ storage: storage })

export const viaggiFlowRouter = Router()
export const massimaDistanzaUtentePOI = 0.3 // massima distanza tra l'utente ed il POI espressa in km
export const mapsFieldMask = "places.id,places.displayName,places.formattedAddress,places.location,places.editorialSummary"

viaggiFlowRouter.post("/convalidaPOI", upload.single("foto"), authenticateToken, async (req, res) => {
    const reqBody: ValidazioneAiRequest = req.body
    const foto = req.file

    if (foto == null)
        return res.status(400).send({ error: "foto non trovata" }) // foto non trovata / nulla

    const imgPath = foto.path
    console.log(imgPath)

    // Dopo aver risposto al client eliminiamo il file temporaneo per evitare spreco di spazio su disco
    res.on("finish", () => {
    fs.unlink(imgPath, (Ex) => {
        if (Ex && Ex.code !== "ENOENT") {
        console.warn("ATTENZIONE: Non è stato possibile eliminare un file temporaneo", Ex);
        }
    });
    });

    
    if (!reqBody.poiId)
        return res.status(400).send({ error: "poiId non valido" }) // poiId non valido / nullo

    const poi = await prisma.puntoDiInteresse.findFirst({
        where: {
            PoiId : reqBody.poiId
        }
    })
    
    if (poi == null)
        return res.status(404).send({error : "POI non trovato"}) // POI non trovato / non valido

    const longUtente = reqBody.longitudine
    const latUtente = reqBody.latitudine

    const distanzaUtentePoi = calcolaDistanzaKm(latUtente, longUtente, poi.Latitudine, poi.Longitudine) // distanza tra l'utente ed il POI in km
    
    if (distanzaUtentePoi >= massimaDistanzaUtentePOI)
        return res.status(403).send({error : "Distanza massima superata"})
    
    const userId = req.user?.userId

    if (!userId)
        return res.status(401).end() // unauthorized (probabilmente ridondante a causa di authenticateToken ma non si sa mai)

    // L'informazione di validazione è sul poi_viaggio, quindi lo estraiamo per verificare se esiste
    const poi_viaggio = await prisma.poi_Viaggio.findFirst({
        where: {
            PoiId: poi.PoiId,
            Viaggio: {
                User: {
                    UserId : userId
                }
            }
        },
        include: {
            Viaggio: {
                include: {
                    User: {
                        select: {
                            UserId: true
                        }
                    }
                }
            }
        }
    })

    if (poi_viaggio == null)
        return res.status(404).send({ error: "non è stato trovato il viaggio/punto di interesse sul tuo account" })

    if (poi_viaggio.Validato == true)
        return res.status(403).send({ error: "Il POI è già stato validato" })
    
    const nomePosto = poi.Nome

    const prompt =
    `Analizza la foto allegata e dimmi se mi trovo effettivamente a ${nomePosto}.
    Rispondi soltanto usando la parola 'si' in caso affermativo, la parola 'no'
    se il luogo indicato non corrisponde a ${nomePosto} e 'errore' se noti che questa foto rappresenta 
    ${nomePosto} ma potrebbe indicare che io non mi trovi effettivamente a ${nomePosto} 
    (foto ad una stampa o ad uno schermo)`

    let esitoAi : GoogleGenAIInteraction
    try
    {
        esitoAi = await sendGeminiImage(prompt, imgPath)
    }
    catch (Ex)
    {
        console.warn(Ex)
        return res.status(503).send({error : "Errore AI durante la validazione"}) // La chiamata all'API di Gemini non ha avuto successo
    }

    const valido = (esitoAi.output_text == "si")

    if (!valido)
        return res.status(403).send({ error: "La validazione ha avuto esito negativo" })

    let xpGuadagnati = 0
    try
    {
        const aggiornato = await convalidaTappaEAggiornaXP(userId, poi_viaggio.PoiId, poi_viaggio.ViaggioId)
        xpGuadagnati = aggiornato.xpGuadagnati
    }
    catch (Ex)
    {
        console.warn("Errore nell'aggiornamento dell'utente e della tappa")
        console.warn(Ex)
        return res.status(500).end()
    }

    const resPayload : ValidazioneAiResponse = {
        valido: valido,
        xpGuadagnati : xpGuadagnati
    }
        
    return res.json(resPayload)
})

// ATTENZIONE: Siccome la questione diventerebbe un po' più complessa (cosa faccio se tutti i luoghi intorno a me sono stati già validati?)
// per ora restituisce anche luoghi che l'utente ha già validato, definito questo dettaglio andrà modificato in base alle nuove specifiche
viaggiFlowRouter.post("/creaItinerario", authenticateToken, async (req, res) => {
    console.log("creazione itinerario")
    const reqBody: CreaItinerarioRequest = req.body
    
    const reqUser = req.user
    if (!reqUser)
        return res.status(401).send("Non sei autenticato correttamente")

    const userData = await getUtenteById(reqUser.userId)
    if (userData == null)
        return res.status(404).send("L'utente con cui sei registrato non esiste")

    const numLuoghi = calculateNumPlacesByCategory(userData, reqBody.numeroLuoghi)
    const promises: Promise<Response>[] = []
    for (let i = 0; i < numLuoghi.length; i++) {
        const categoryTags = getCategoryTags(numLuoghi[i].categoria)
        promises[i] = SearchNearby(reqBody.longitudine, reqBody.latitudine, Math.floor(reqBody.raggioRicerca), numLuoghi[i].nLuoghi, categoryTags, mapsFieldMask)
    }


    const responses = await Promise.all(promises)
    for (let i = 0; i < responses.length; i++)
    {
        const x = responses[i]

        if (!x.ok)
            return res.status(500).send("C'è stato un errore nel chiamare le API di maps")
    }
    let numLuoghiTrovati = 0
    let googleMapsData : GoogleMapsData[] = [] 
    for (let i = 0; i < responses.length; i++)
    {
        const x = responses[i]
        let data: { places: GoogleMapsData[] } | undefined | null = await x.json()
        if (!data || !data.places || numLuoghi[i].nLuoghi == 0)
            continue
        
        const categoria = numLuoghi[i].categoria
        data.places?.forEach(x => x.category = categoria)
        googleMapsData = googleMapsData.concat(data.places)
        numLuoghiTrovati += data?.places?.length
    }


    if (numLuoghiTrovati == 0)
        return res.status(404).send("Non abbiamo trovato luoghi pertinenti!")

    
    try
    {
        const response = await inizializzaViaggio(userData.UserId, reqBody, googleMapsData)
        if (!response)
            throw Error()

        console.log(response.viaggio.puntiDiInteresse)

        return res.json(response)
    }
    catch(Ex)
    {
        console.warn(Ex)
        return res.status(500).send("C'è stato un problema nel salvare il viaggio!")
    }
    
    
    

})

function getCategoryTags(category : Categoria)
{
    // per ora, per semplicità teniamo tutto hardcoded, se ce n'è bisogno c'è spazio per spostare questi dati sul DB
    switch (category)
    {
        case Categoria.Monumenti :
            return ["historical_place", "cultural_landmark","monument", "castle"]
        case Categoria.Musei :
            return ["museum", "art_gallery","performing_arts_theater"]
        case Categoria.Svago :
            return ["tourist_attraction", "observation_deck", "botanical_garden", "zoo", "amusement_park", "water_park", "planetarium"]
        case Categoria.Natura :
            return ["park", "national_park", "state_park", "hiking_area", "beach", "campground"]
        default : return [""]
    }
    
}