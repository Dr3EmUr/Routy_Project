
# 🌍 Routy

### Trasforma ogni viaggio in un'avventura!

Routy è un'applicazione dedicata al mondo dei viaggi, progettata per rendere l'esplorazione del mondo un'esperienza più coinvolgente e gratificante.

Attraverso l'integrazione di funzionalità per la pianificazione dei viaggi, la geolocalizzazione e meccaniche di gamification, Routy trasforma i normali spostamenti in esperienze interattive, incentivando gli utenti a scoprire nuove destinazioni e monitorare i propri progressi.

## 📖 Indice

- [Descrizione del progetto](#-descrizione-del-progetto)
- [Funzionalità principali](#-funzionalità-principali)
- [Tecnologie utilizzate](#-tecnologie-utilizzate)
- [Struttura del progetto](#-struttura-del-progetto)
- [Installazione e configurazione](#-installazione-e-configurazione)
- [Variabili d'ambiente](#-variabili-dambiente)

## 🌟 Descrizione del progetto

Routy nasce con l'obiettivo di integrare elementi di gamification nell'esperienza di viaggio.

L'applicazione consente agli utenti di organizzare i propri viaggi, creare itinerari ed esplorare diverse destinazioni, attraverso un sistema di gamification basato su punti esperienza (XP), livelli e obiettivi (achievement).

L'integrazione di funzionalità di pianificazione dei viaggi e servizi basati sulla posizione geografica permette di rendere la scoperta di nuovi luoghi un'esperienza maggiormente interattiva e stimolante.

## ✨ Funzionalità principali

### 🗺️ Gestione dei viaggi e degli itinerari

- Creazione e gestione di itinerari di viaggio.
- Personalizzazione dei viaggi attraverso un sistema di profilazione.
- Pianificazione dei viaggi futuri attraverso la lista dei desideri.

### 🏆 Sistema di gamification

- Accumulo di punti esperienza (XP).
- Avanzamento attraverso diversi livelli.
- Sblocco di obiettivi (Badge) e monitoraggio dei progressi personali.

### 📍 Mappe e geolocalizzazione

- Esplorazione delle destinazioni attraverso mappe interattive.
- Utilizzo di funzionalità di geolocalizzazione per interagire con le posizioni geografiche.
- Validazione di punti di interesse basata su geolocalizzazione e AI

## 🛠️ Tecnologie utilizzate

Il progetto utilizza le seguenti tecnologie:

| Tecnologia | Descrizione |
|---|---|
| TypeScript | Linguaggio di programmazione utilizzato per lo sviluppo dell'applicazione |
| Node.js | Ambiente di esecuzione JavaScript lato server |
| PostgreSQL | Sistema di gestione del database relazionale |
| ExpressJS | Framework per lo sviluppo di backend in JavaScript |
| Kotlin | Linguaggio di programmazione utilizzato per lo sviluppo del client Android |

## 📁 Struttura del progetto

Il repository è organizzato secondo una struttura che separa il componente client dal componente server.

```text
Routy_Project/
│
├── Client/                      # Applicazione frontend
│   |
│   └── local.default.properties # Modello delle variabili d'ambiente client
├── Server/                      # Applicazione backend
│   │
│   ├── package.json             # Dipendenze e configurazione Node.js
│   ├── tsconfig.json            # Configurazione TypeScript
│   ├── .env.example             # Modello delle variabili d'ambiente server
│   │
│   └── ...                      # Altri file e directory del backend
│
├── .gitignore                   # File e directory esclusi da Git
│
└── README.md                    # Documentazione del progetto
```
## 🚀 Installazione e configurazione

### Prerequisiti

Prima di procedere con l'installazione, è necessario disporre dei seguenti strumenti:

- [Node.js](https://nodejs.org/)
- [npm](https://www.npmjs.com/)
- [PostgreSQL](https://www.postgresql.org/)
- [Android studio](https://developer.android.com/studio?hl=it)

Inoltre, l'app si basa su API esterne, in particolare quelle di google maps (places, autocomplete, android map) 
e Gemini, quindi è prima necessario ottenere le rispettive chiavi API

### Installazione

1. Clonare il repository:

```bash
git clone https://github.com/Dr3EmUr/Routy_Project.git
```

2. Accedere alla directory del progetto:

```bash
cd Routy_Project/Server
```

3. Installare le dipendenze:

```bash
npm install
```
4. Creare il database su PostgreSQL

5. Configurare la struttura del database usando gli appositi comandi

```bash
npx prisma db push
npx prisma generate client
```

6. Configurare le variabili d'ambiente nel server in un file `.env` utilizzando la struttura del file `.env.example` fornito nel repository.

7. Configurare le variabili d'ambiente nel server in un file `secrets.properties` utilizzando la struttura del file `local.defaults.properties` fornito nel repository.

### Avvio dell'applicazione

Per avviare il Server, esegui il comando
```bash
npm run start
```

Per avviare il Client, apri la cartella Client con Android Studio ed esegui il progetto

## ⚙️ Variabili d'ambiente

Routy utilizza variabili d'ambiente per gestire la configurazione dell'applicazione e le informazioni sensibili.

Per configurare l'ambiente di sviluppo del server, creare un file `.env` nel server partendo dal modello fornito:

```bash
cp .env.example .env
```

Per configurare l'ambiente di sviluppo del client, creare un file `secrets.properties` nel server partendo dal modello fornito:

```bash
cp local.defaults.properties
```

Successivamente, configurare le variabili richieste secondo le indicazioni dei rispettivi file

**Nota:** i file `.env` e `secrets.properties` non devono essere caricati nel repository, poiché potrebbero contenere credenziali e informazioni sensibili.

<p align="center">
  Realizzato con ❤️ per gli amanti dei viaggi e della scoperta.
</p>
