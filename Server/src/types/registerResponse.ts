import { User } from "../generated/prisma/client"
import { UtenteClient } from "./utenteClient"

export type RegisterResponse =
{
    utente: UtenteClient,
    token: string
}