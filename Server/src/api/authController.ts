import { Router } from "express"
import { prisma } from "../db.ts"
import { getJWTSecret } from "../env.ts"
import { AuthUserPayload } from "../interfaces/authUserPayload.ts"
import { LoginResponse } from "../types/loginResponse.ts"
import { RegisterRequest } from "../types/registerRequest.ts"
import { RegisterResponse } from "../types/registerResponse.ts"
import { getUtenteClientFromUtente } from "../types/utenteClient.ts"
import bcrypt from "bcrypt"
import jwt from "jsonwebtoken"
import calculateBadgeStats from "../logic/badgeStats.ts"
export const authRouter = Router()

authRouter.post("/login", async (req, res) =>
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
    const token = jwt.sign(tokenPayload, jwtSecret)
    const badgeUserData = await calculateBadgeStats(user.UserId)

    const responsePayload : LoginResponse = {
        token : token,
        utente: utenteClient,
        badgeUserData : badgeUserData
    }
    return res.json(responsePayload)
})

authRouter.post("/register", async (req, res) => {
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

    if (reqBody.password == null
        || reqBody.email == null
        || reqBody.username == null)
        return res.status(400).end() // richiesta mal formata (dati fondamentali nulli)
    
    const passwordHash = await bcrypt.hash(reqBody.password, 13)    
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

    return res.send(responsePayload)    
})