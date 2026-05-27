/**
 * Copy frontend/src → frontend/dist (production static bundle).
 */
import { cpSync, existsSync, mkdirSync, rmSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const root = join(dirname(fileURLToPath(import.meta.url)), "..");
const src = join(root, "src");
const dist = join(root, "dist");

if (!existsSync(src)) {
  console.error("Missing src/ — run from frontend root.");
  process.exit(1);
}

if (existsSync(dist)) {
  rmSync(dist, { recursive: true, force: true });
}

mkdirSync(dist, { recursive: true });
cpSync(src, dist, { recursive: true });
// Alias locales → i18n for bundles still fetched from /i18n/
const locales = join(src, "locales");
const distI18n = join(dist, "i18n");
if (existsSync(locales)) {
  const syncTargets = [
    distI18n,
    join(root, "i18n"),
    join(root, "locales"),
    join(root, "public", "i18n"),
  ];
  for (const target of syncTargets) {
    mkdirSync(target, { recursive: true });
    cpSync(locales, target, { recursive: true });
  }
}
console.log("Built:", dist);
