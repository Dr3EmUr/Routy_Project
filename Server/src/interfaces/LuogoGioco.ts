/**
    Oggetto: Interfaccia LuogoGioco
    Compito: Quello di arricchire quelle che sono le già esistenti informaizoni di Maps, come il nome, ...
    aggiungendo ad esmepio i punti esperienza e le affinità con gli archetipi:
    CULTURALE, CULINARIO, NATURA, DIVERTIMENTO
    Questo è l'output pulito che passerai alla mappa e alla UI
*/

export interface LuogoGioco {
    id: string;
    nome: string;
    coordinate: {
        lat: number;
        lng: number;
    };
    categoria: string;
    puntiEsperienza: number;
    dettagli: {
        stelle: number;
        numeroRecensioni: number;
        apertoOra: boolean;
    };
} 