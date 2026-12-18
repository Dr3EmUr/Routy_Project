import { Categoria } from "../generated/prisma/enums"
export type GoogleMapsData = {
    
    "id": string
    "formattedAddress": string
    "location": {
        "latitude": number,
        "longitude": number
    },
    "displayName": {
        text: string,
        languageCode : string
    }
    "category" : Categoria
}