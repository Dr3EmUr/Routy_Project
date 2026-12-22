import { Router } from "express";
import { authenticateToken } from "../auth.ts";
import { prisma } from "../db.ts";

export const userRouter = Router()
// Aggiorna i pesi/preferenze dell'archetipo dell'utente (valori tra 0 e 1)
userRouter.post("/ModificaArchetipo", authenticateToken, async (req, res) => {
  const userId = req.user?.userId;
  if (userId == null) {
    res.status(401).json({ error: "Utente non autenticato" });
    return;
    }
    
    console.log("Modifica archetipo")

  const { musei, svago, monumenti, natura } = req.body ?? {};
  const valori = { musei, svago, monumenti, natura };

  for (const [chiave, valore] of Object.entries(valori)) {
    if (
      typeof valore !== "number" ||
      !Number.isFinite(valore) ||
      valore < 0 ||
      valore > 1
    ) {
      res.status(400).json({
        error: `Il campo '${chiave}' deve essere un numero compreso tra 0 e 1`,
      });
      return;
    }
  }

  try {
    const utenteAggiornato = await prisma.user.update({
      where: { UserId: userId },
      data: { musei, svago, monumenti, natura },
      select: {
        UserId: true,
        Username: true,
        musei: true,
        svago: true,
        monumenti: true,
        natura: true,
      },
    });

    res.status(200).json(utenteAggiornato);
  } catch (error) {
    console.error("Errore in /ModificaArchetipo:", error);
    res
      .status(500)
      .json({ error: "Errore interno durante l'aggiornamento dell'archetipo" });
  }
});