import express from "express"  
import jwt from "jsonwebtoken"
import { getJWTSecret, getServerPort } from "./env.ts";
import { AuthUserPayload } from "./interfaces/authUserPayload.ts";
import bcrypt from "bcrypt"
import { prisma } from "./db.ts";
import { RegisterRequest } from "./types/registerRequest.ts";
import { getUtenteClientFromUtente, UtenteClient } from "./types/utenteClient.ts";
import { User } from "./generated/prisma/client.ts";
import { RegisterResponse } from "./types/registerResponse.ts";
import { LoginResponse } from "./types/loginResponse.ts";
const app = express()
const port = getServerPort();

app.use(express.json())

// testing endpoint, purpose is to return your own username if you were logged in, to delete in production
app.get("/", async (req,res) => {
    /*
    const authHeader = req.headers["authorization"]
    const token = authHeader && authHeader.split(' ')[1];
    if (token) {

        const p = jwt.decode(token) as AuthUserPayload | undefined;
        console.log(p?.username)    
        return res.json(p?.username)
    }
    else
        return res.send("No auth was found!")*/
    return res.json(await prisma.user.findMany())
})

app.post("/login", async (req,res) =>
{
    const reqBody: LoginRequest = req.body
    console.log("login")
    console.log(reqBody)
    const user = await prisma.user.findFirst({
        where : {
            OR : [
                {Username : reqBody.identificativo},
                {Email : reqBody.identificativo}
            ],
             
        }
    })

    if (user == null)
        return res.status(404).end() // utente non trovato
    
    const dbPassword = user.PasswordHash
    const isPasswordCorrect = await bcrypt.compare(reqBody.password,dbPassword)

    if (!isPasswordCorrect)
        return res.status(401).end() // password sbagliata

    const utenteClient = getUtenteClientFromUtente(user)

    const jwtSecret = getJWTSecret();
    const tokenPayload : AuthUserPayload = {
        username: user.Username,
        userId: user.UserId,
        email: user.Email
    }
    const token = jwt.sign(tokenPayload,jwtSecret)

    const responsePayload : LoginResponse = {
        token : token,
        utente : utenteClient
    }
    return res.json(responsePayload)
})

app.post("/register", async (req, res) => {
    const reqBody: RegisterRequest = req.body

    console.log("register")
    console.log(reqBody)
    
    const found = await prisma.user.findFirst({
        where: {
            OR: [
                { Username: reqBody.username },
                { Email: reqBody.email}
            ]
        }
    })

    if (found != null && found != undefined)
        return res.status(409).end() // duplicato

    console.log(reqBody.username)

    if (reqBody.password == null
        || reqBody.email == null
        || reqBody.username == null)
        return res.status(400).end() // richiesta mal formata (dati fondamentali nulli)
    
    console.log("password not null")
    const passwordHash = await bcrypt.hash(reqBody.password, 13)
    console.log(passwordHash)
    
    const ddnObrobrioGrezzo = reqBody.dataDiNascita as unknown as string
    const dataDiNascita = new Date(ddnObrobrioGrezzo)

    if (isNaN(dataDiNascita.getTime())) // data di nascita non valida
        return res.status(400).end()
    

    // Potevo trovare un modo più pulito per convertire tra i due modelli? Si. Sticazzi? si.
    const user = { // da implementare metodo di conversione generale
        Username: reqBody.username,
        Email : reqBody.email,
        PasswordHash: passwordHash,
        Nome: reqBody.nome,
        Cognome: reqBody.cognome,
        DataDiNascita: dataDiNascita
    }
    const nuovoUtente = await prisma.user.create({
        data : user
    })
    const utenteClient = getUtenteClientFromUtente(nuovoUtente)

    const tokenPayload: AuthUserPayload = {
        userId: nuovoUtente.UserId,
        username: nuovoUtente.Username,
        email: nuovoUtente.Email
    }
    const token = jwt.sign(tokenPayload, getJWTSecret())

    const responsePayload : RegisterResponse = {
        utente : utenteClient,
        token : token
    }

    console.log("fine")
    return res.send(responsePayload)    
})

app.listen(port, (err) => {
    if (err)
    {
        console.warn(err.message)
    }
    else
        console.log(`Server listening at http://localhost:${port}`);
})
