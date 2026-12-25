// Area: COMMON - fresh JSON payloads
import { readFileSync } from "node:fs";
import { resolve } from "node:path";

export function loadPayload<T>(file: string): T {
  return JSON.parse(
    readFileSync(resolve(process.cwd(), "src/test/resources/payloads", file), "utf8")
  ) as T;
}
