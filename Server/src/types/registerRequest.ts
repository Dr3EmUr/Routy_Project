import { User } from "../generated/prisma/client"
import { UtenteClient } from "./utenteClient"

export type RegisterRequest =
{
    userId: number;
    username: string;
    email : string
    password: string | null;
    nome: string | null;
    cognome: string | null;
    dataDiNascita: Date | null;
    
}