import { LuogoGioco } from "../interfaces/LuogoGioco";

/** Funzione che prende la risposta JSON di SearchNearby e la trasforma */ 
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

        const out: LuogoGioco = {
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
    })
}