// Area: COMMON - authenticated scenario state
import { config } from "./config";
import { TestWorld } from "./world";
import { login } from "../../api/common/authApi";

export async function authenticate(world: TestWorld, role: "admin" | "client") {
  if (!config[role].password) throw new Error(`Missing ${role} password`);
  const result = await login(world.api, role, config[role]);
  const data = result.body.data;
  if (result.status !== 200 || !data?.token)
    throw new Error(`${role} login prerequisite failed: HTTP ${result.status}`);
  if (role === "admin") world.adminToken = data.token;
  else world.clientToken = data.token;
  return data;
}

export async function startAdminUiSession(world: TestWorld) {
  const data = await authenticate(world, "admin");
  const session = {
    token: data.token,
    expiresAt: data.expiresAt,
    username: data.user.username,
    fullName: data.user.fullName
  };
  await world.ui.addInitScript(
    ([key, value]) => window.localStorage.setItem(key, value),
    ["qa.admin.session", JSON.stringify(session)]
  );
}
