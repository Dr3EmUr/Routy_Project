import express from "express"  
import jwt from "jsonwebtoken"
import { getJWTSecret, getServerPort } from "./env.ts";
import { AuthUserPayload } from "./interfaces/authUserPayload.ts";
import bcrypt from "bcrypt"
import { prisma } from "./db.ts";
import { RegisterRequest } from "./types/registerRequest.ts";
import { UtenteClient } from "./types/utenteClient.ts";
import { User } from "./generated/prisma/client.ts";
const app = express()
const port = getServerPort();

app.use(express.json())

// testing endpoint, purpose is to return your own username if you were logged in, to delete in production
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
        return res.status(404) // utente non trovato
    
    const dbPassword = user.PasswordHash
    const isPasswordCorrect = await bcrypt.compare(reqBody.password,dbPassword)

    if (!isPasswordCorrect)
        return res.status(401) // password sbagliata

    const jwtSecret = getJWTSecret();
    const userPayload : AuthUserPayload = {
        username: user.Username,
        userId: user.UserId,
        email: user.Email
    }

    const token = jwt.sign(userPayload,jwtSecret)
    return res.json(token)
})

app.post("/register", async (req, res) => {
    const reqBody: RegisterRequest = req.body
    const reqUser = reqBody.utente

    await prisma.user.delete({
        where : {UserId:1}
    })

    console.log("register")
    console.log(reqUser)
    
    const found = await prisma.user.findFirst({
        where: {
            OR: [
                { Username: reqUser.username },
                { Email: reqUser.email}
            ]
        }
    })

    console.log(found)

    if (found != null && found != undefined)
        return res.status(409) // duplicato

    console.log("non duplicato")
    console.log(reqBody.utente.username)

    if (reqUser.password == null
        || reqUser.email == null
        || reqUser.username == null)
        return res.status(400) // richiesta mal fatta (dati fondamentali nulli)
    
    console.log("password not null")
    const passwordHash = await bcrypt.hash(reqUser.password, 13)
    console.log(passwordHash)
    
    const ddnObrobrioGrezzo = reqUser.dataDiNascita as unknown as string
    const dataDiNascita = new Date(ddnObrobrioGrezzo)

    // Potevo trovare un modo più pulito per convertire tra i due modelli? Si. Sticazzi? si.
    const user = { // da implementare metodo di conversione generale
        Username: reqUser.username,
        Email : reqUser.email,
        PasswordHash: passwordHash,
        Nome: reqUser.nome,
        Cognome: reqUser.cognome,
        DataDiNascita: dataDiNascita,
        musei: reqUser.musei,
        monumenti: reqUser.monumenti,
        natura: reqUser.natura,
        svago: reqUser.svago,
        expTotali: reqUser.expTotali
    }
    const nuovoUtente = await prisma.user.create({
        data : user
    })

    const payload: AuthUserPayload = {
        userId: nuovoUtente.UserId,
        username: nuovoUtente.Username,
        email: nuovoUtente.Email
    }

    const token = jwt.sign(payload, getJWTSecret())
    console.log("fine")
    return res.send(token)    
})

app.listen(port, (err) => {
    if (err)
    {
        console.warn(err.message)
    }
    else
        console.log(`Server listening at http://localhost:${port}`);
})
