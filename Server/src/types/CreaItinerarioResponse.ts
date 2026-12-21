import { Categoria, Viaggio } from "../generated/prisma/client"

export type CreaItinerarioResponse = {
    viaggi: {
        id: number,
        destinazione: string,
        paese: string,
        categoria: Categoria,
        tappePreviste: number,
        latitudine: number,
        longitudine: number,
        puntiDiInteresse: [
            id: string,
            nome: string,
            categoria: string,
            descrizione : string | null
        ]
    }
}