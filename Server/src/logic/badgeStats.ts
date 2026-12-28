import { prisma } from "../db.ts";
import { Categoria } from "../generated/prisma/enums";
import { BadgeUserData } from "../types/BadgeUserData";

export default async function calculateBadgeStats(userId : number)
{
    const badgeUserData: BadgeUserData = {
        poiMuseiConvalidati: 0,
        poiMonumentiConvalidati: 0,
        poiSvagoConvalidati: 0,
        poiNaturaConvalidati: 0,
        poiConvalidati: 0,
        viaggiCompletati: 0,
        viaggiIniziati: 0
    }

    badgeUserData.poiMuseiConvalidati = await getNumberOfValidatedPOIsByCategory(userId, "Musei")
    badgeUserData.poiMonumentiConvalidati = await getNumberOfValidatedPOIsByCategory(userId, "Monumenti")
    badgeUserData.poiSvagoConvalidati = await getNumberOfValidatedPOIsByCategory(userId, "Svago")
    badgeUserData.poiNaturaConvalidati = await getNumberOfValidatedPOIsByCategory(userId, "Natura")

    badgeUserData.poiConvalidati = await getNumberOfValidatedPOIs(userId) // in teoria dovrebbe essere la somma degli altri 4 ma teniamo così per sicurezza

    badgeUserData.viaggiCompletati = await getNumViaggiCompletati(userId)
    badgeUserData.viaggiIniziati = await getNumViaggiIniziati(userId)

    return badgeUserData
}

async function getNumberOfValidatedPOIsByCategory(userId: number, category : Categoria)
{
    return await prisma.poi_Viaggio.count({
        where: {
            Viaggio: { UserId: userId } ,
            PuntoDiInteresse: { Categoria: category },
            Validato : true
        }
    })
}

async function getNumberOfValidatedPOIs(userId: number)
{
    return await prisma.poi_Viaggio.count({
        where: {
            Viaggio: { UserId: userId },
            Validato : true
        }
    })
}

async function getNumViaggiCompletati(userId: number)
{
    return await prisma.viaggio.count({
        where: {
            UserId: userId,
            AND: [
                { PoiViaggi: { some: {} } }, // non-empty list
                { PoiViaggi: { every: { Validato : true },},},
            ],
        }
        
    })
}

async function getNumViaggiIniziati(userId: number)
{
    return await prisma.viaggio.count({
        where: {
            UserId: userId,
            PoiViaggi: { some: {Validato : true} }
        }
        
    })
}