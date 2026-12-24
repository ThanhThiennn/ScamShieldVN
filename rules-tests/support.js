import { initializeTestEnvironment } from "@firebase/rules-unit-testing";
import { readFileSync } from "node:fs";
import { before, after } from "node:test";
import { setLogLevel } from "firebase/firestore";

if (!/^127\.0\.0\.1:\d{1,5}$/.test(process.env.FIRESTORE_EMULATOR_HOST ?? "")) throw Error("Local Firestore required");
setLogLevel("silent");
let env;
before(async () => {
  env = await initializeTestEnvironment({
    projectId: "demo-scamshield-vn",
    firestore: { rules: readFileSync(new URL("../firestore.rules", import.meta.url), "utf8") }
  });
  await env.clearFirestore();
});
after(async () => env?.cleanup());
export const db = (user, verified = true) => (user ?
  env.authenticatedContext(user, {email_verified: verified, email: user + "@example.test"}) : env.unauthenticatedContext()).firestore();
export const withClaims = (uid,claims) => env.authenticatedContext(uid,claims).firestore();
export const seedLocal = callback => env.withSecurityRulesDisabled(ctx => callback(ctx.firestore()));
