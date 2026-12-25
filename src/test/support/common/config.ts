// Area: COMMON - environment settings
import "dotenv/config";

export const config = {
  baseUrl: process.env.BASE_URL ?? "http://localhost:8080",
  admin: {
    username: process.env.ADMIN_USER ?? "admin",
    password: process.env.ADMIN_PASSWORD ?? ""
  },
  client: {
    username: process.env.CLIENT_USER ?? "user",
    password: process.env.CLIENT_PASSWORD ?? ""
  },
  headless: process.env.HEADLESS !== "false",
  allowWrites: process.env.ALLOW_TEST_WRITES === "true"
};

export function requireWrites() {
  const url = new URL(config.baseUrl);
  if (!config.allowWrites || !["localhost", "127.0.0.1"].includes(url.hostname))
    throw new Error("Use a dedicated local database; enable ALLOW_TEST_WRITES.");
}
