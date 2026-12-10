import { User } from "../generated/prisma/client"
import { UtenteClient } from "./utenteClient"

export type RegisterRequest =
{
    utente : UtenteClient
}