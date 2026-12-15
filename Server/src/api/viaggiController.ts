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

const storage = multer.diskStorage({
    destination(req, file, callback) {
        callback(null,"./uploads")
    },
})

const upload = multer({ storage: storage })

export const viaggiRouter = Router()
export const massimaDistanzaUtentePOI = 0.3 // massima distanza tra l'utente ed il POI espressa in km

viaggiRouter.post("/convalidaPOI", upload.single("foto"), authenticateToken, async (req, res) => {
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

    const distanzaUtentePoi = haversineDistanceKM(latUtente, longUtente, poi.Latitudine, poi.Longitudine) // distanza tra l'utente ed il POI in km
    
    if (distanzaUtentePoi >= massimaDistanzaUtentePOI)
        return res.status(403).send({error : "Distanza massima superata"})
    
    const userId = req.user?.userId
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

    const updatedPoi_Viaggio = await prisma.poi_Viaggio.update({
        where: {
            PoiId_ViaggioId: {
                PoiId: poi_viaggio.PoiId,
                ViaggioId: poi_viaggio.ViaggioId
            }
        },
        data: {
            Validato : true
        }
    })

    if (!updatedPoi_Viaggio)
        return res.status(404).send({ error: "Non è stato possibile validare il punto di interesse" })

    const resPayload : ValidazioneAiResponse = {
        valido : valido
    }
        
    return res.json(resPayload)
})

function haversineDistanceKM(lat1Deg : number, lon1Deg : number, lat2Deg : number, lon2Deg: number) {
    function toRad(degree : number) {
        return degree * Math.PI / 180;
    }
    
    const lat1 = toRad(lat1Deg);
    const lon1 = toRad(lon1Deg);
    const lat2 = toRad(lat2Deg);
    const lon2 = toRad(lon2Deg);
    
    const { sin, cos, sqrt, atan2 } = Math;
    
    const R = 6371; // earth radius in km 
    const dLat = lat2 - lat1;
    const dLon = lon2 - lon1;
    const a = sin(dLat / 2) * sin(dLat / 2)
            + cos(lat1) * cos(lat2)
            * sin(dLon / 2) * sin(dLon / 2);
    const c = 2 * atan2(sqrt(a), sqrt(1 - a)); 
    const d = R * c;
    return d; // distance in km
}

viaggiRouter.post("/creaItinerario", authenticateToken, (req,res) => {
    const reqBody : CreaItinerarioRequest = req.body

    SearchNearby(reqBody.longitudine,reqBody.latitudine,reqBody.raggioRicerca,reqBody.numeroLuoghi,)

})