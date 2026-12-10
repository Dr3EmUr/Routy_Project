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