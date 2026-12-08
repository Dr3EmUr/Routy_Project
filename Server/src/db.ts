import { PrismaPg } from "@prisma/adapter-pg";
import { getDbConnectionString } from "./env";
import { PrismaClient } from "./generated/prisma/client";

export const prisma = new PrismaClient({
  adapter: new PrismaPg({ connectionString: getDbConnectionString() })
})