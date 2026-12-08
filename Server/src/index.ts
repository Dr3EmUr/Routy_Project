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

app.get("/", (req,res) => {
    const authHeader = req.headers["authorization"]
    const token = authHeader && authHeader.split(' ')[1];
    if (token) {

        const p = jwt.decode(token) as AuthUserPayload | undefined;
        console.log(p?.username)    
        return res.json(p?.username)
    }
    else
        return res.send("No auth was found!")
})

app.post("/login", (req,res) =>
{
    const {username, password, email} = req.body
    // assume db check of credentials

    console.log("Login request")

    const jwtSecret = getJWTSecret();
    const userPayload : AuthUserPayload = {
        username: username,
        userId: "1234", // lo si troverebbe nel db
        email: email
    }

    const token = jwt.sign(userPayload,jwtSecret)

    return res.json(token)
})

app.listen(port, (err) => {
    if (err)
    {
        console.warn(err.message)
    }
    else
        console.log(`Server listening at http://localhost:${port}`);
})
