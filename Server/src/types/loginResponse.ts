import  { User } from "../generated/prisma/client.ts"
import { BadgeUserData } from "./BadgeUserData.ts"
import { UtenteClient } from "./utenteClient.ts"
export type LoginResponse = {
    token: string,
    utente: UtenteClient,
    badgeUserData : BadgeUserData
}