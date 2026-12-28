import { Categoria, StatoViaggio, Viaggio } from "../generated/prisma/client"

export type CreaItinerarioResponse = {
    viaggio: {
        id: number,
        destinazione: string,
        paese: string,
        categoria: "IN_CORSO" | "CRONOLOGIA" | "LISTA_DESIDERI",
        tappePreviste: number,
        latitudine: number,
        longitudine: number,
        puntiDiInteresse: {
                id: string,
                nome: string,
                categoria: string,
                descrizione : string | null,
                indirizzo: string,
                latitudine: number,
                longitudine: number,
                convalidato: boolean,
                expPremio: number
            }[]
            
        
    }
}