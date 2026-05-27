/**
 * Sửa chuỗi tiếng Việt bị lỗi (UTF-8 đọc nhầm Latin-1) trong main.js.
 */
import { readFileSync, writeFileSync } from "node:fs";
import { join, dirname } from "node:path";
import { fileURLToPath } from "node:url";

const root = join(dirname(fileURLToPath(import.meta.url)), "..");
const targets = [
  join(root, "src/assets/js/main.js"),
  join(root, "public/assets/js/main.js"),
];

function mojibakeScore(s) {
  return (s.match(/Ã|áº|Ä|â€|Æ°|á»|Quáº/g) || []).length;
}

function fixMojibake(s) {
  if (mojibakeScore(s) === 0) return s;
  try {
    const decoded = Buffer.from(s, "latin1").toString("utf8");
    if (mojibakeScore(decoded) < mojibakeScore(s)) return decoded;
  } catch {
    /* ignore */
  }
  return s;
}

for (const file of targets) {
  const raw = readFileSync(file, "utf8");
  const before = mojibakeScore(raw);
  if (before === 0) {
    console.log("OK (no fix needed):", file);
    continue;
  }
  const fixed = fixMojibake(raw);
  const after = mojibakeScore(fixed);
  writeFileSync(file, fixed, "utf8");
  console.log("Fixed:", file, "mojibake", before, "->", after);
}
