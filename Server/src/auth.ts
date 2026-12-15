import jwt, { JwtPayload } from "jsonwebtoken"
import express from "express"
import { getJWTSecret } from "./env.ts";
import { AuthUserPayload } from "./interfaces/authUserPayload";

/**
 * Middleware Express per autenticare un endpoint
 * @param req la richiesta
 * @param res la risposta
 * @param next il prossimo middleware
 * @returns una risposta http in caso negativo, nulla in caso positivo
 */
export function authenticateToken(

    req: express.Request, res: express.Response, next: express.NextFunction) {
  const JWT_SECRET = getJWTSecret()
  const authHeader = req.headers['authorization'];
  // Expects header format: "Authorization: Bearer <token>"
  const token = authHeader && authHeader.split(' ')[1];

  if (!token) {
    return res.status(401).json({ message: 'Missing token' });
  }

  jwt.verify(token, JWT_SECRET, (err, decoded) => {
    if (err) {
      // Token is invalid or expired
      return res.status(401).json({ message: 'Invalid or expired token' });
      }

    req.user = decoded as AuthUserPayload | undefined;
    next();
  });
}