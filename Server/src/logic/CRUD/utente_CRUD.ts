// Server/src/CRUD/utente_CRUD.ts
import { prisma } from '../../db.ts';
import { Prisma } from '../../generated/prisma/client'; // oppure '../generated/client'
// CREATE
export async function createUtente(data: Prisma.UserCreateInput) {
  return await prisma.user.create({
    data,
  });
}

// READ (singolo per ID)
export async function getUtenteById(UserId: number) { // usa string se l'id è UUID
  return await prisma.user.findUnique({
    where: { UserId},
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