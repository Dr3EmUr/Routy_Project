import { GoogleGenAI } from "@google/genai";

/**
 * ottiene l'api key dal file .env
 * IMPORTANTE
 * immagazzinare chiavi API nel repository è cattiva pratica, oltre che
 * essere una pesante falla di sicurezza, quando clonate il repository create un
 * file .env nella cartella Server e scriveteci API_KEY=(l'effettiva chiave)
 */
function getApiKey() {
    const key = process.env["API_KEY"]
    return key ? key : ""
}

/**
 * ottiene la chiave api per gemini dal file .env
 * (stesse avvertenze della funzione getApiKey per riprodurre le sue funzionalità
 * nel vostro ambiente di sviluppo)
 */
function getGeminiKey() {
    const key = process.env["GEMINI_KEY"]
    return key ? key : ""
}

export async function callGemini()
{
    const geminiClient = new GoogleGenAI({ apiKey: getGeminiKey() })
    const content = await geminiClient.models.generateContent({
        model: "gemini-3.5-flash-lite",
        contents: "Hello!"
    })
        
    console.log(content.text);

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
        "includedTypes": includedTypes,
        "maxResultCount": maxResultCount,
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
            "X-Goog-Api-Key": getApiKey(),
            "X-Goog-FieldMask": fieldMask
        },
        body: JSON.stringify(body)
    })
}

//--------------------------------------------------------------------------------------------------
// Oggetto: Interfaccia LuogoGioco
// Compito: Quello di arricchire quelle che sono le già esistenti informaizoni di Maps, come il nome, ...
// aggiungendo ad esmepio i punti esperienza e le affinità con gli archetipi:
// ## CULTURALE ## CULINARIO ## NATURA ## DIVERTIMENTO ##
// Questo è l'output pulito che passerai alla mappa e alla UI

export interface LuogoGioco {
    id: string;
    nome: string;
    coordinate: {
        lat: number;
        lng: number;
    };
    categoria: string;
    puntiEsperienza: number;
    dettagli: {
        stelle: number;
        numeroRecensioni: number;
        apertoOra: boolean;
    };
} 

//-------------------------------------------------------------------------------------------------------
// Oggetto: funzione elaboraLuoghiConPunti
// Funzione che prende la risposta JSON di SearchNearbyPlus e la trasforma
export function elaboraLuoghiConPunti(datiGrezziGoogle: any): LuogoGioco[] {
    // Se Google non trova nulla, restituisci un array vuoto
    if (!datiGrezziGoogle || !datiGrezziGoogle.places) {
        console.log("Dati non trovati")
        return [];
    }

    // .map() trasforma ogni luogo di Google nel tuo formato LuogoGioco
    return datiGrezziGoogle.places.map((place: any) => {
        
        // 1. Estrazione sicura dei dati (con valori di default se mancano)
        const stelle = place.rating || 0;
        const recensioni = place.userRatingCount || 0;
        const apertoOra = place.currentOpeningHours?.openNow ?? false;
        const tipi = place.types || [];

        // 2. IL TUO ALGORITMO PER I PUNTI ESPERIENZA (esempio personalizzabile)
        let xp = 10; // Punti base per aver visitato il luogo

        // Bonus popolarità (più recensioni = posto più famoso/affollato)
        if (recensioni > 1000) xp += 50;
        else if (recensioni > 200) xp += 25;

        // Bonus qualità (stelle)
        if (stelle >= 4.5) xp += 30;

        // Bonus categoria (es. i musei e le chiese danno più XP dei bar)
        if (tipi.includes("museum") || tipi.includes("church")) {
            xp += 40;
        }

        // Bonus se il posto è attualmente aperto
        if (apertoOra) {
            xp += 15;
        }

        const out : LuogoGioco = {
            id: place.id,
            nome: place.displayName?.text || "Luogo sconosciuto",
            coordinate: {
                lat: place.location.latitude,
                lng: place.location.longitude
            },
            categoria: tipi[0] || "luogo",
            puntiEsperienza: xp,
            dettagli: {
                stelle: stelle,
                numeroRecensioni: recensioni,
                apertoOra: apertoOra
            }
        };

        // 3. Restituzione dell'oggetto pulito pronto per la mappa
        return out
    });
}