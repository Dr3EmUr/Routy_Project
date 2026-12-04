import express from "express"  
import jwt from "jsonwebtoken"
import { getJWTSecret, getServerPort } from "./env.ts";
import { AuthUserPayload } from "./interfaces/authUserPayload.ts";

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
    console.log(`Server listening at http://0.0.0.0:${port}`);
})