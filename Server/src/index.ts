import { randomUUID } from "crypto";
import express from "express";
import { authenticateToken } from "./auth.ts";
import { prisma } from "./db.ts";
import { getServerPort } from "./env.ts";
import { authRouter } from "./api/authController.ts";
import { viaggiFlowRouter } from "./api/viaggiFlowController.ts";
import { Categoria, StatoViaggio } from "./generated/prisma/client.ts";
import type { Prisma } from "./generated/prisma/client.ts";
import { userRouter } from "./api/userController.ts";
import { viaggiRouter } from "./api/viaggiController.ts";

const app = express();
const port = getServerPort();

app.use(express.json());
app.use("/auth", authRouter);
app.use("/viaggi", viaggiFlowRouter);
app.use("/viaggi", viaggiRouter);
app.use("/user", userRouter);


app.listen(port, (err) => {
  if (err) {
    console.warn(err.message);
  } else {
    console.log(`Server listening at http://localhost:${port}`);
  }
});