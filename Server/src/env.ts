/**
 * ottiene l'api key dal file .env
 * IMPORTANTE
 * immagazzinare chiavi API nel repository è cattiva pratica, oltre che
 * essere una pesante falla di sicurezza, quando clonate il repository create un
 * file .env nella cartella Server e scriveteci API_KEY=(l'effettiva chiave)
 */
export function getMapsApiKey() {
    const key = process.env["API_KEY"]
    return key ? key : ""
}

/**
 * ottiene la chiave api per gemini dal file .env
 * (stesse avvertenze della funzione getApiKey per riprodurre le sue funzionalità
 * nel vostro ambiente di sviluppo)
 */
export function getGeminiApiKey() {
    const key = process.env["GEMINI_KEY"]
    return key ? key : ""
}
/**
 * Restituisce la porta configurata oppure la porta default
 * @returns La porta su cui mettere in ascolto il server
 */
export function getServerPort() {
    try
    {
        const envValue = process.env["PORT"]
        if (!envValue)
            throw new Error()

        const port = parseInt(envValue)
        return port
    }
    catch
    {
        return 3000 // default value
    }
    
}

    /**
 * Restituisce la stringa di connessione al database
 * @returns la stringa di connessione al database
 */
export function getDbConnectionString() {
    const connectionString = process.env["DATABASE_URL"]
    return connectionString ? connectionString : ""
}
/**
 * Restituisce il segreto JWT usato per validare / firmare i token JWT
 * @returns Il segreto JWT
 */
export function getJWTSecret() {
    const port = process.env["JWT_SECRET"]
    return port ? port : "@#D3f4ult_S3cr3t#Xx"
}