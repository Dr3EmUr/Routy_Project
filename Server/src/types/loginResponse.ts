import  { User } from "../generated/prisma/client.ts"
import { UtenteClient } from "./utenteClient.ts"
type LoginResponse = {
    token: string,
    utente : UtenteClient
}