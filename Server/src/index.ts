import express, { Router } from "express"  
import { prisma } from "./db.ts";
import { getServerPort } from "./env.ts";
import { authRouter } from "./api/auth.ts";

const app = express()
const port = getServerPort();

app.use(express.json())
app.use("/auth",authRouter)
app.listen(port, (err) => {
    if (err)
    {
        console.warn(err.message)
    }
    else
        console.log(`Server listening at http://localhost:${port}`);
})
