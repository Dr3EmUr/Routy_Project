import { elaboraLuoghiConPunti, SearchNearby, sendGeminiImage } from "./api.ts";

// esempio di utilizzo della funzione sendGeminiImage()
try {
    const res = await sendGeminiImage("descrivi questa immagine", "./src/images/colosseo.jpg");
    console.log(res.output_text)
}
catch (ex)
{
    console.log("something went wrong with the gemini request: ")
    console.log(ex)
}
