import { readFileSync, writeFileSync } from "node:fs";
import { join, dirname } from "node:path";
import { fileURLToPath } from "node:url";

const root = join(dirname(fileURLToPath(import.meta.url)), "..");
const files = [
  join(root, "src/pages/dashboard/assets.html"),
  join(root, "pages/dashboard/assets.html"),
];

const loading =
  '<tbody id="assetTableBody">\n                  <tr><td colspan="11" style="text-align:center;padding:24px">Đang tải dữ liệu…</td></tr>\n                </tbody>';

for (const file of files) {
  let html = readFileSync(file, "utf8");
  html = html.replace(/<tbody id="assetTableBody">[\s\S]*?<\/tbody>/, loading);
  writeFileSync(file, html, "utf8");
  console.log("Updated", file);
}
