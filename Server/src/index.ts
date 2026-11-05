import { SearchNearby } from "./api.ts";

// piccolo esempio dell'utilizzo dell'api
console.log(await (await SearchNearby(41.1253, 16.8667, 1500.0)).json())
