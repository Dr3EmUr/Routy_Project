import { AuthUserPayload } from "../interfaces/authUserPayload";

declare global {
  namespace Express {
    interface Request {
      user?: AuthUserPayload;
    }
  }
}