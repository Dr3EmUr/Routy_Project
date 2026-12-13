import  { User } from "../generated/prisma/client.ts"
import { UtenteClient } from "./utenteClient.ts"
export type LoginResponse = {
    token: string,
    utente : UtenteClient
}