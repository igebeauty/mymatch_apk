import fs from 'fs';
import path from 'path';
import vm from 'vm';
import { fileURLToPath } from 'url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const repoRoot = path.resolve(__dirname, '../..');
const outPath = path.resolve(__dirname, '../app/src/main/assets/data/zodiac_bundle.json');

const scripts = [
  'translate/ui.js',
  'translate/signs-en.js',
  'translate/signs-nl.js',
  'translate/signs-eu-west.js',
  'translate/signs-eu-east.js',
  'translate/signs-world.js',
  'signs/zodiac-data.js',
];

const sandbox = { window: {} };
sandbox.window = sandbox;
vm.createContext(sandbox);

for (const rel of scripts) {
  const fullPath = path.join(repoRoot, rel);
  const code = fs.readFileSync(fullPath, 'utf8');
  vm.runInContext(code, sandbox, { filename: rel });
}

const S = sandbox.SUNSIGNS;
if (!S || !S.LANGUAGES || !S.SIGN_ORDER || !S.SIGNS || !S.UI_TRANSLATIONS || !S.SIGNS_BY_LANG) {
  throw new Error('Failed to load SUNSIGNS data from website scripts.');
}

const bundle = {
  languages: S.LANGUAGES,
  signOrder: S.SIGN_ORDER,
  signs: S.SIGNS,
  ui: S.UI_TRANSLATIONS,
  signsByLang: S.SIGNS_BY_LANG,
};

fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, JSON.stringify(bundle), 'utf8');

console.log(
  `Exported zodiac_bundle.json (${Math.round(fs.statSync(outPath).size / 1024)} KB): ` +
    `${bundle.languages.length} languages, ${bundle.signOrder.length} signs.`
);
