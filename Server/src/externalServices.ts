import { GoogleGenAI } from "@google/genai";
import fs from "fs"
import { getMapsApiKey, getGeminiApiKey } from "./env.ts";

/**
 * 
 * @param text il testo da mandare a gemini insieme all'immagine
 * @param imgPath il percorso verso l'immagine (e.g. ./src/images/colosseo.jpg)
 * @returns un GoogleGenAiInteraction che contiene le informazioni della risposta (estraete il testo con sendGeminiImage().output_text) 
 */
export async function sendGeminiImage(text : string, imgPath : string)
{
    const geminiClient = new GoogleGenAI({ apiKey: getGeminiApiKey(), apiVersion: "v1beta"})
    const imgBytes = fs.readFileSync(imgPath)
    const imgString = imgBytes.toString("base64")
    
    const content = await geminiClient.interactions.create({
        model: "gemini-3.1-flash-lite",
        input: [{
            type: "text",
            text : text
        },
            {
                type: "image",
                data: imgString,
                mime_type: "image/jpeg"
            }
        ]
    })
        
    return content;

}

/**
 * Cerca i posti vicini alla posizione geografica specificata e ne estrae le informazioni specificate
 * @param longitude la longitudine del posto in cui cercare
 * @param latitude la latitudine del posto in cui cercare
 * @param radius La massima distanza dal punto indicato in cui cercare
 * @param maxResultCount il massimo numero di risultati che possono essere restituiti dalla richiesta
 * @param includedTypes I tipi di posti che vengono cercati nell'area geografica scelta (di default cerca bar), trovate tutti i tipi sulla tabella il cui link è su discord
 * @param fieldMask I tipi di dato che vengono effettivamente estratti dal posto cercato; anche questi li trovate sulla tabella il cui link è su discord; di default restituisce solo nome e indirizzo
 * @returns Una promise che contiene la risposta HTTP della richiesta effettuata
 */
export function SearchNearby(
    longitude: number,
    latitude: number,
    radius: number,
    maxResultCount: number = 20,
    includedTypes = ["cafe", "bar"],
    fieldMask = "places.id,places.displayName,places.formattedAddress,places.location,places.rating,places.userRatingCount,places.currentOpeningHours,places.types"    
)
{
    const body = {
        "includedPrimaryTypes": includedTypes,
        "maxResultCount": maxResultCount,
        "languageCode": "it",
        "regionCode" : "IT",
        "locationRestriction": {
            "circle": {
            "center": {
                "latitude": longitude,
                "longitude": latitude
            },
            "radius": radius
            }
        }
        }
    return fetch("https://places.googleapis.com/v1/places:searchNearby", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-Goog-Api-Key": getMapsApiKey(),
            "X-Goog-FieldMask": fieldMask
        },
        body: JSON.stringify(body)
    })
}