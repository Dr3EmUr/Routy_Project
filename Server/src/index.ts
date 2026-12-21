import express, { Router } from "express"  
import { prisma } from "./db.ts";
import { getServerPort } from "./env.ts";
import { authRouter } from "./api/authController.ts";
import { viaggiRouter } from "./api/viaggiController.ts";
import { authenticateToken } from "./auth.ts";

const app = express()
const port = getServerPort();

app.use(express.json())
app.use("/auth", authRouter)
app.use("/viaggi", viaggiRouter)

type ModificaArchetipoRequest = {
    musei: number,
    // e tutti gli altri
}

type ModificaArchetipoResponse = {
    // vuota
}

app.post("/ModificaArchetipo", authenticateToken, (req,res) => {
    req.user?.userId
})

app.listen(port, (err) => {
    if (err)
    {
        console.warn(err.message)
    }
    else
        console.log(`Server listening at http://localhost:${port}`);
})
