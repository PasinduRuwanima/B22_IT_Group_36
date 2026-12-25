// Area: COMMON - one World per scenario
import { World, setWorldConstructor, setDefaultTimeout } from "@cucumber/cucumber";
import { APIRequestContext, BrowserContext, Page } from "@playwright/test";
import { ApiResult } from "../../api/common/apiClient";

setDefaultTimeout(120_000);

export class TestWorld extends World {
  api!: APIRequestContext;
  context?: BrowserContext;
  page?: Page;
  adminToken?: string;
  clientToken?: string;
  lastResponse?: ApiResult;
  readonly state = new Map<string, unknown>();
  readonly cleanup: (() => Promise<void>)[] = [];

  get ui(): Page {
    if (!this.page) throw new Error("Tag the scenario @ui");
    return this.page;
  }

  get admin(): string {
    if (!this.adminToken) throw new Error("Authenticate admin first");
    return this.adminToken;
  }

  response<T = unknown>(): ApiResult<T> {
    if (!this.lastResponse) throw new Error("No captured response");
    return this.lastResponse as ApiResult<T>;
  }
}

setWorldConstructor(TestWorld);
