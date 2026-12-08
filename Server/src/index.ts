import express from "express"  
import { getDbConnectionString, getServerPort } from "./env.ts";
import { PrismaClient } from "./generated/prisma/client.ts"
import { PrismaPg } from "@prisma/adapter-pg"
import type { User } from "./generated/prisma/client.ts";

const prisma = new PrismaClient({
  adapter: new PrismaPg({ connectionString: getDbConnectionString() })
})

const result = await prisma.user.findMany({
    
})

result.forEach((el) => {
    console.log(el.Username);
})
/*
const app = express()
const port = getServerPort();

app.use(express.json())

// server stuff

app.listen(port, () => {
    console.log(`Server listening at http://localhost:${port}`);
})*/