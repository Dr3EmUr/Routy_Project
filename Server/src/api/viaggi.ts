import { Router } from "express";
import multer from "multer";
import { ValidazioneAiRequest } from "../types/ValidazioneAiRequest.ts";
import fs from "node:fs"
import { sendGeminiImage } from "../externalServices.ts";
const storage = multer.diskStorage({
    destination(req, file, callback) {
        callback(null,"/uploads")
    },
})

const upload = multer({ storage: storage })

export const viaggiRouter = Router()
export const massimaDistanzaUtentePOI = 1000 // massima distanza tra l'utente ed il POI

viaggiRouter.post("/convalidaPOI", upload.single("foto"), async (req, res) => {
    const reqBody: ValidazioneAiRequest = req.body
    const foto = req.file

    if (foto == null)
        return res.status(400).end()
    
    const path = foto.destination + "/" + foto.filename

    try
    {
        const resp = await sendGeminiImage("Descrivimi questa foto", path)
        console.log(resp.output_text)
    }
    catch (Ex)
    {
        console.log(Ex)
        return res.send(500)
    }
    
    //fs.writeFileSync("./lames.png",foto.buffer)
    
    return res.status(200).end()
})

