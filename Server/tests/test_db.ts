import 'dotenv/config';
import { prisma } from '../src/db.js';
import { createUtente, getAllUtenti } from '../src/repositories/utenteRepository.js';
//--------------------------------------------------------------------------------------------
// QUESTO FILE permette di aggiungere un utente nel database e fa vedere quelli già esistenti
//--------------------------------------------------------------------------------------------
async function main() {
  // 1. Scrittura su PostgreSQL tramite il layer CRUD
  const nuovoUtente = await createUtente({
    Username: "Giovanni123",
    PasswordHash: "Cenzino2026",
    Nome: "Giovanni",
    Cognome: "Mignogna",
    musei: 0.4,
    monumenti: 0.1,
    natura: 0.2,
    svago: 0.15,
    expTotali: 0
  });

  console.log('Record appena creato:', nuovoUtente);

  // 2. Lettura da PostgreSQL per conferma
  const utenti = await getAllUtenti();
  console.log('Tutti gli utenti nel DB:', utenti);
}

main()
  .catch((e) => {
    console.error('Errore query:', e);
  })
  .finally(async () => {
    // Chiude la connessione al DB così il terminale termina l'esecuzione
    await prisma.$disconnect();
  });
