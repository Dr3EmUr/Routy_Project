import { elaboraLuoghiConPunti, SearchNearby } from "./api.ts";

// piccolo esempio dell'utilizzo dell'api
const res = await (await SearchNearby(41.1253, 16.8667, 1500.0)).json()
console.log(res)
const luoghiUtili = elaboraLuoghiConPunti(res)

console.log(luoghiUtili)