// Area: COMMON - transport; no test assertions
import { APIRequestContext } from "@playwright/test";

export interface ApiBody<T = unknown> {
  success: boolean;
  message: string;
  data?: T;
  errors?: Record<string, string>;
}

export interface ApiResult<T = unknown> {
  status: number;
  body: ApiBody<T>;
}

export type Query = Record<string, string | number | boolean>;

export interface ApiOptions {
  method: string;
  url: string;
  token?: string;
  body?: object | string;
  query?: Query;
}

export async function apiRequest<T = unknown>(
  api: APIRequestContext,
  options: ApiOptions
): Promise<ApiResult<T>> {
  const headers: Record<string, string> = { Accept: "application/json" };
  if (options.token) headers.Authorization = `Bearer ${options.token}`;
  if (options.body !== undefined) headers["Content-Type"] = "application/json";
  const res = await api.fetch(options.url, {
    method: options.method,
    headers,
    data: options.body,
    params: options.query,
    failOnStatusCode: false
  });
  const text = await res.text();
  return { status: res.status(), body: (text ? JSON.parse(text) : {}) as ApiBody<T> };
}
