import 'dotenv/config';
import { prisma } from '../src/db.js';
import { createUtente, getAllUtenti, getUtentiByMinExp} from '../src/CRUD/utente_CRUD.js';

