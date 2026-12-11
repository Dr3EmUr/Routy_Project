import { prisma } from '../src/db.js';
import { createUtente, getAllUtenti } from '../src/CRUD/utente_CRUD.js';

async function main() {
  // 1. Scrittura su PostgreSQL tramite il layer CRUD
  const nuovoUtente = await createUtente({
    email: 'test@routy.it',
    // aggiungi qui gli altri campi obbligatori del model User (es. username, password, ecc.)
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