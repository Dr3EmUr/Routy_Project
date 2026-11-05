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
    fieldMask = "places.displayName,places.formattedAddress"    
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