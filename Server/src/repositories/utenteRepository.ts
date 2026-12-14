// Server/src/repositories/utenteRepository.ts
import { prisma } from "../generated/prisma/client.ts";

// Recupera un utente tramite ID
export async function getUtenteById(id: number) {
  return await prisma.utente.findUnique({
    where: { id },
    // Se vuoi escludere la password dai dati restituiti:
    select: {
      id: true,
      username: true,
      email: true,
      xp: true,
      livello: true,
      archetipo: true,
    },
  });
}

// Recupera un utente tramite email (utile per il login)
export async function getUtenteByEmail(email: string) {
  return await prisma.utente.findUnique({
    where: { email },
  });
}

// Esempio per la gamification di Routy: aggiunge XP dopo una tappa
export async function aggiungiXpUtente(id: number, puntiGuadagnati: number) {
  return await prisma.utente.update({
    where: { id },
    data: {
      xp: { increment: puntiGuadagnati },
    },
  });
}