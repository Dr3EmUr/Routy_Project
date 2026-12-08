import express from "express"  
import { getDbConnectionString } from "./env.ts";
import { PrismaClient } from "./generated/prisma/client.ts"
import { PrismaPg } from "@prisma/adapter-pg"
import type { User } from "./generated/prisma/client.ts";
import jwt from "jsonwebtoken"
import { getJWTSecret, getServerPort } from "./env.ts";
import { AuthUserPayload } from "./interfaces/authUserPayload.ts";

const prisma = new PrismaClient({
  adapter: new PrismaPg({ connectionString: getDbConnectionString() })
})

const result = await prisma.user.findMany({
    
})

result.forEach((el) => {
    console.log(el.Username);
})

const app = express()
const port = getServerPort();

app.use(express.json())

app.use((req,res,next) => {})

app.get("/", (req,res) => {
    res.send(JSON.stringify("Hello!"))
    const authHeader = req.headers["authorization"]
    const token = authHeader && authHeader.split(' ')[1];
    if (token != undefined) {

        const p = jwt.decode(token) as AuthUserPayload | undefined;
        console.log(p?.username)        
    }
})

app.post("/login", (req,res) =>
{
    const {username, password, email} = req.body
    // assume db check of credentials

    const jwtSecret = getJWTSecret();
    const userPayload : AuthUserPayload = {
        username: username,
        userId: "1234", // lo si troverebbe nel db
        email: email
    }

    const token = jwt.sign(userPayload,jwtSecret)

    return res.json(token)
})

app.listen(port, () => {
    console.log(`Server listening at http://localhost:${port}`);
})
