import { chromium } from 'playwright';
import { readFile } from 'node:fs/promises';
import { pathToFileURL } from 'node:url';
import { resolve } from 'node:path';
const file = resolve('tools/akari-device-simulator/index.html');
const html = await readFile(file, 'utf8');
const browser = await chromium.launch({ headless: true });
try {
 const page = await browser.newPage({ viewport: { width: 390, height: 844 } });
 await page.goto(pathToFileURL(file).href);
 await page.getByRole('button', { name: /Library/ }).click();
 if (!(await page.locator('#screenHint').textContent()).includes('library')) throw new Error('Library navigation did not update');
 if (!(await page.locator('#navCheck').isChecked())) throw new Error('Navigation check not recorded');
 await page.locator('#size').selectOption('320x700');
 if (!(await page.locator('#sizeCheck').isChecked())) throw new Error('Viewport size check not recorded');
 await page.getByRole('button', { name: 'Toggle theme' }).click();
 if (!(await page.locator('#themeCheck').isChecked())) throw new Error('Theme toggle check not recorded');
 await page.locator('#screen').evaluate(el => { el.scrollTop = el.scrollHeight; el.dispatchEvent(new Event('scroll')); });
 if (!(await page.locator('#scrollCheck').isChecked())) throw new Error('Scroll check not recorded');
 const dimensions = await page.locator('#device').evaluate(el => ({width: el.offsetWidth, height: el.offsetHeight}));
 if (dimensions.width !== 320 || dimensions.height !== 700) throw new Error('Device viewport dimensions mismatch');
 console.log('PASS: simulator loads, navigation, viewport, theme and scrolling interactions work.');
} finally { await browser.close(); }
