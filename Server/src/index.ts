import express from "express"  
import jwt from "jsonwebtoken"
import { getJWTSecret, getServerPort } from "./env.ts";
import { AuthUserPayload } from "./interfaces/authUserPayload.ts";
import bcrypt from "bcrypt"
import { prisma } from "./db.ts";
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
    const reqBody : LoginRequest = req.body 
    // Incompleto

    const user = await prisma.user.findFirst({
        where : {
            OR : [
                {Username : reqBody.identificativo},
                {Email : reqBody.identificativo}
            ],
             
        }
    })

    if (user == null)
        return res.status(404)
    
    const jwtSecret = getJWTSecret();
    const userPayload : AuthUserPayload = {
        username: user.Username,
        userId: user.UserId,
        email: user.Email
    }

    const token = jwt.sign(userPayload,jwtSecret)
    return res.json(token)
})

app.post("/register", async (req,res) => {
    //const reqBody : RegisterRequest = req.body
})

app.listen(port, (err) => {
    if (err)
    {
        console.warn(err.message)
    }
    else
        console.log(`Server listening at http://localhost:${port}`);
})
