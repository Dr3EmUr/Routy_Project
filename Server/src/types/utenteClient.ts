import { User } from "../generated/prisma/client";

export type UtenteClient = {
 UserId: number;
 Username: string;
 Nome: string | null;
 Cognome: string | null;
 DataDiNascita: Date | null;
 musei: number;
 monumenti: number;
 natura: number;
 svago: number;
 expTotali: number;
}