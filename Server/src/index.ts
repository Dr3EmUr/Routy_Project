import express from "express"  
import { getServerPort } from "./env.ts";

const app = express()
const port = getServerPort();

app.use(express.json())

app.get("/", (req,res) => {
    res.send(JSON.stringify("Hello!"))
})

app.listen(port, () => {
    console.log(`Server listening at http://0.0.0.0:${port}`);
})