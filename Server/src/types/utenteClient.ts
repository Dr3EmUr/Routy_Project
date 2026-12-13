import { User } from "../generated/prisma/client";

export type UtenteClient = {
 userId: number;
 username: string;
 email : string
 password: string | null;
 nome: string | null;
 cognome: string | null;
 dataDiNascita: Date | null;
 musei: number;
 monumenti: number;
 natura: number;
 svago: number;
 expTotali: number;
}

export function getUtenteClientFromUtente(utente : User)
{
    return {
        userId : utente.UserId,
        username: utente.Username,
        email: utente.Email,
        password : null,
        nome: utente.Nome,
        cognome: utente.Cognome,
        dataDiNascita: utente.DataDiNascita,
        musei: utente.musei,
        monumenti: utente.monumenti,
        natura: utente.natura,
        svago: utente.svago,
        expTotali: utente.expTotali
    }
}