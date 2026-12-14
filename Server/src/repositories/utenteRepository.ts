// Server/src/repositories/utenteRepository.ts
import { prisma } from '../db.ts';
import { Prisma } from '../generated/prisma/client'; // sostituisci con il nome del tuo file
import bcrypt from "bcrypt"; // oppure la funzione di hashing che usi già in auth.ts

export async function createUtente(data: Prisma.UserCreateInput) {
  return await prisma.user.create({
    data,
  });
}

// READ (lista completa)
export async function getAllUtenti() {
  return await prisma.user.findMany();
} 

// UPDATE
export async function updateUtente(UserId: number, data: Prisma.UserUpdateInput) {
  return await prisma.user.update({
    where: { UserId},
    data,
  });
}

// DELETE
export async function deleteUtente(UserId: number) {
  return await prisma.user.delete({
    where: { UserId },
  });
}

//Ottieni l'utente attrevrso l'Username
export async function getUtenteByUsername(Username : string) {
  return await prisma.user.findFirst({
    where: { Username },
  });
}

export async function getUtentiByMinExp (minExp : number) {
  return await prisma.user.findMany({
    where : {
      expTotali : {gte : minExp},
    },
    orderBy: {
      expTotali: 'desc',
    },
  });
}
// Recupera un utente tramite ID
export async function getUtenteById(id: number) {
  return await prisma.user.findUnique({
    where: { UserId: id },
    select: {
      UserId: true,
      Username: true,
      Email: true,
      Nome: true,
      Cognome: true,
      DataDiNascita: true,
      musei: true,
      monumenti: true,
      natura: true,
      svago: true,
      expTotali: true,
    },
  });
}

// Recupera un utente tramite email (utile per il login)
export async function getUtenteByEmail(email: string) {
  return await prisma.user.findFirst({
    where: { Email: email },
  });
}

// Esempio per la gamification di Routy: aggiunge XP dopo una tappa
export async function aggiungiXpUtente(id: number, puntiGuadagnati: number) {
  return await prisma.user.update({
    where: { UserId: id },
    data: {
      expTotali: { increment: puntiGuadagnati },
    },
  });
}

// questa funzione permette di vedere quanti viaggi, in base all'utente, quest'ultimo ha completato
export async function numViaggiCompletati(id: number): Promise<number> {
  return await prisma.viaggio.count({
    where: {  
      UserId: id,
      StatoViaggio: "Completato",
    },
  });
}

// questa funzione permette di vedere quanti viaggi, in base all'utente, quest'ultimo NON ha completato
export async function numViaggiNonCompletati(id: number): Promise<number> {
  return await prisma.viaggio.count({
    where: {  
      UserId: id,
      StatoViaggio: "InCorso",
    },
  });
}

// 1. Elimina un utente dato il suo UserId
export async function eliminaUtente(idUtente: number) {
  return await prisma.user.delete({
    where: { UserId: idUtente },
  });
}

// 2. Visualizza tutti i POI collegati ai viaggi di un utente
export async function visualizzaPOIUtenteTotali(idUtente: number) {
  return await prisma.pOI_Viaggio.findMany({
    where: {
      viaggio: {
        UserId: idUtente,
      },
      // Se vuoi restituire solo i POI già convalidati, decommenta la riga sotto:
      // Validato: true,
    },
    include: {
      puntoDiInteresse: true,
    },
  });
}

// 3. Conta il numero totale di viaggi di un utente (in qualsiasi stato)
export async function numTotaleViaggi(idUtente: number): Promise<number> {
  return await prisma.viaggio.count({
    where: {
      UserId: idUtente,
    },
  });
}

// 4. Aggiorna solo la password dell'utente
export async function aggiornaPassword(idUtente: number, newPassword: string) {
  const passwordHash = await bcrypt.hash(newPassword, 10);

  return await prisma.user.update({
    where: { UserId: idUtente },
    data: {
      PasswordHash: passwordHash,
    },
  });
}

// 5. Modifica sia Username che PasswordHash dell'utente
export async function modificaCredenziali(
  idUtente: number,
  newNomeUtente: string,
  newPassword: string
) {
  const passwordHash = await bcrypt.hash(newPassword, 10);

  return await prisma.user.update({
    where: { UserId: idUtente },
    data: {
      Username: newNomeUtente,
      PasswordHash: passwordHash,
    },
  });
}

// 6. Restituisce gli XP totali accumulati dall'utente (da questo poi in Client dare il Livello raggiunto con funzione)
export async function getXPTotali(idUtente: number): Promise<number> {
  const utente = await prisma.user.findUnique({
    where: { UserId: idUtente },
    select: { expTotali: true },
  });

  return utente?.expTotali ?? 0;
}

export async function getPercentMusei(idUtente: number): Promise<number> {
  const utente = await prisma.user.findUnique({
    where: { UserId: idUtente },
    select: { musei: true },
  });

  return utente?.musei ?? 0;
}

export async function getPercentSvago(idUtente: number): Promise<number> {
  const utente = await prisma.user.findUnique({
    where: { UserId: idUtente },
    select: { svago: true },
  });

  return utente?.svago ?? 0;
}

export async function getPercentNatura(idUtente: number): Promise<number> {
  const utente = await prisma.user.findUnique({
    where: { UserId: idUtente },
    select: { natura: true },
  });

  return utente?.natura ?? 0;
}

export async function getPercentMonumenti(idUtente: number): Promise<number> {
  const utente = await prisma.user.findUnique({
    where: { UserId: idUtente },
    select: { monumenti: true },
  });

  return utente?.monumenti ?? 0;
}
