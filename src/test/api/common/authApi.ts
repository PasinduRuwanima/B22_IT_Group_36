// Area: COMMON - login prerequisites (not scored cases)
import { APIRequestContext } from "@playwright/test";
import { apiRequest } from "./apiClient";

export interface LoginData {
  token: string;
  expiresAt: string;
  user: { username: string; fullName: string };
}

export function login(
  api: APIRequestContext,
  role: "admin" | "client",
  body: { username: string; password: string }
) {
  const url =
    role === "admin" ? "/api/admin/auth/login" : "/api/client/public/auth/login";
  return apiRequest<LoginData>(api, { method: "POST", url, body });
}
