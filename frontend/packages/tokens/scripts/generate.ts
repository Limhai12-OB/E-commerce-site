// Writes css/theme.css from src/tokens.ts. Run after changing a token: pnpm --filter @commerce/tokens generate
import { writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

import { renderThemeCss } from '../src/theme.ts';

const target = fileURLToPath(new URL('../css/theme.css', import.meta.url));
writeFileSync(target, renderThemeCss());
console.log(`Wrote ${target}`);
