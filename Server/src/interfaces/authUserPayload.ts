import { JwtPayload } from 'jsonwebtoken';

export interface AuthUserPayload extends JwtPayload {
    userId: string;
    username: string;
    email: string;
}