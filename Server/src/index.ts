import express from "express"  
import { getServerPort } from "./env";

const app = express()
const port = getServerPort();

app.use(express.json())

// server stuff

app.listen(port, () => {
    console.log(`Server listening at http://localhost:${port}`);
})