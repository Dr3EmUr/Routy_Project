import { Categoria, User } from "../generated/prisma/client.ts"

/**
 * Questa funzione, utile per la creazione di un nuovo viaggio, calcola il numero di luoghi da cercare
 * per ogni categoria di luogo
 * @param userData l'utente in questione
 * @param numLuoghi il numero di luoghi da restituire
 * @returns Il numero di luoghi da cercare per categoria
 */
export function calculateNumPlacesByCategory(userData : User, numLuoghi : number)
{
    
    const numCategorie = [
        { categoria: Categoria.Musei, percentualeLuoghi: userData.musei },
        { categoria: Categoria.Monumenti, percentualeLuoghi: userData.monumenti },
        { categoria: Categoria.Svago, percentualeLuoghi: userData.svago },
        { categoria: Categoria.Natura, percentualeLuoghi: userData.natura },
    ].toSorted( (a,b) => b.percentualeLuoghi - a.percentualeLuoghi)

    /* nel calcolo del numero di luoghi da restituire per la categoria i-esima ci mettiamo
     il prodotto tra la percentuale di affinità ed il numero totale di luoghi da restituire
     per pesare correttamente il numero di luoghi, poi facciamo il floor per avere un numero intero.
     Il problema di non avere abbastanza luoghi per soddisfare la richiesta verrà soddisfatto a breve */
    const nLuoghiRichiesti = numLuoghi
    const nLuoghi : number[] = []
    let nLuoghiTot = 0
    for (let i = 0; i < numCategorie.length; i++)
    {
        const nLuogoBase = Math.floor((numCategorie[i].percentualeLuoghi * nLuoghiRichiesti))
        nLuoghi[i] = nLuogoBase
        nLuoghiTot += nLuoghi[i]
    }
    

    // Sicuramente ci sarà un numero finito di luoghi mancanti. Scorriamo in ordine l'array dei luoghi per categoria
    // e gli aggiungiamo un luogo finchè non avremo abbastanza luoghi da soddisfare la richiesta
    let luoghiMancanti = nLuoghiRichiesti - nLuoghiTot
    while (luoghiMancanti > 0)
    {
        let i = 0;
        nLuoghi[i] += 1
        luoghiMancanti -= 1

        if (i == numCategorie.length - 1)
            i = 0
        else
            i++
    }

    // convertiamo i dati ottenuti nel formato giusto per l'output di questa funzione
    const out : CategoryNumPlaces[] = numCategorie.map((x, i) => {
        return {
            "categoria": x.categoria,
            "nLuoghi": nLuoghi[i]
        }
    })

    return out
}

export type CategoryNumPlaces = {
    categoria: Categoria,
    nLuoghi: number,
}