/*import { Client } from 'pg';
import dotenv from 'dotenv';

// Carica le variabili d'ambiente dal file .env
dotenv.config();

const client = new Client({
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    host: process.env.DB_HOST,
    port: parseInt(process.env.DB_PORT || '5432'),
    database: process.env.DB_NAME,
});

const connectDB = async () => {
    try {
        await client.connect();
        console.log('Connessione a PostgreSQL stabilita');
        
        // Query di test
        const res = await client.query('SELECT NOW()');
        console.log('Orario del server DB:', res.rows[0]);
    } catch (err) {
        console.error('Errore di connessione al database:', err);
    } finally {
        await client.end();
    }
};

connectDB();*/