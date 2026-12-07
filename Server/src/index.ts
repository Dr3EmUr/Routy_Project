import express from "express"  
import { getDbConnectionString, getServerPort } from "./env.ts";
import { PrismaClient } from "./generated/prisma/client.ts"
import { PrismaPg } from "@prisma/adapter-pg"

const prisma = new PrismaClient({
  adapter: new PrismaPg({ connectionString: getDbConnectionString() })
})
const user = {
    Nome: "Marco",
    Cognome: "Chiapperini",
    PasswordHash: "AsdSD",
    Username: "Dr3EmUr"
}

await prisma.user.create({
    data: user
})
/*
const app = express()
const port = getServerPort();

app.use(express.json())

// server stuff

app.listen(port, () => {
    console.log(`Server listening at http://localhost:${port}`);
})*/