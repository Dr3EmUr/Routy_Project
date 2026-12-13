import { JwtPayload } from 'jsonwebtoken';

export interface AuthUserPayload extends JwtPayload {
    userId: number;
    username: string;
    email: string;
}