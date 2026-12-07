'use strict';

const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const main = path.resolve(__dirname, '../../app/src/main');
const themes = path.join(main, 'assets/web/themes');
const pack = path.join(themes, 'theme-redwood-coop-tote');
const base = path.join(themes, 'theme-2/assets');
const file = (name) => fs.readFileSync(path.join(pack, name));
const digest = (bytes) => crypto.createHash('sha256').update(bytes).digest('hex');
const webp = (name) => {
  const bytes = file(name);
  assert.equal(bytes.toString('ascii', 0, 4), 'RIFF', name);
  assert.equal(bytes.toString('ascii', 8, 12), 'WEBP', name);
  return bytes;
};

// CategoryIcons.kt and the widget renderer open reference + ".png", including rarely used catalog entries.
const catalog = vm.runInNewContext(fs.readFileSync(path.join(base, 'category-icons/catalog.js'), 'utf8') + '\nThemeTwoCategoryIconCatalog');
assert.deepEqual(fs.readdirSync(path.join(pack, 'assets/category-icons')).sort(),
  Array.from(catalog.icons, icon => icon.id + '.png').sort());
for (const {id} of catalog.icons) {
  const bytes = file('assets/category-icons/' + id + '.png');
  assert.equal(bytes.readUInt32BE(0), 0x89504e47, id);
  assert.ok(bytes.readUInt32BE(16) >= 32 && bytes.readUInt32BE(20) >= 32, id);
}

for (const name of fs.readdirSync(base, {withFileTypes:true}).filter(entry => entry.isFile())) {
  const bytes = file('assets/' + name.name);
  if (!name.name.endsWith('.svg')) continue;
  const ids = data => Array.from(data.toString().matchAll(/<symbol\b[^>]*\bid="([^"]+)"/g), m => m[1]).sort();
  assert.deepEqual(ids(bytes), ids(fs.readFileSync(path.join(base, name.name))), name.name);
}
for (const name of fs.readdirSync(path.join(base, 'manual-entry'))) webp('assets/manual-entry/' + name);

const entries = ['books','aa','reimburse','budget','iou','installment','subscriptions','wishes','calendar','gift','gear','stats','credit','cooling'];
const widget = ['widget-mark','widget-add','widget-voice','privacy-lock'];
for (const group of [entries, widget]) assert.equal(new Set(group.map(n => digest(webp('assets/objects/' + n + '.webp')))).size, group.length);

const scenes = ['home','ledger','manual','plans','settings','picker'];
assert.equal(new Set(scenes.map(n => digest(webp('previews/' + n + '.webp')))).size, scenes.length);

for (const name of fs.readdirSync(pack).filter(n => n.endsWith('.css'))) {
  for (const url of file(name).toString().matchAll(/url\(["']?([^)'"]+)["']?\)/g)) {
    if (url[1].startsWith('data:')) continue;
    assert.ok(url[1].startsWith('assets/'), name + ' references external art: ' + url[1]);
    assert.ok(fs.statSync(path.join(pack, url[1])).isFile(), url[1]);
  }
}

const kt = fs.readFileSync(path.join(main, 'java/net/ankio/ledger/ui/theme/redwoodcooptote/RedwoodCoopToteAppearance.kt'), 'utf8');
const panels = fs.readFileSync(path.join(main, 'java/net/ankio/ledger/ui/theme/AppAppearance.kt'), 'utf8')
  .match(/enum class NativePanelId\s*\{([^}]+)\}/)[1].match(/[A-Z_]+/g);
for (const id of panels) assert.ok(kt.includes('NativePanelId.' + id), 'Missing native panel: ' + id);
for (const part of kt.matchAll(/-> "([a-z-]+)"/g)) webp('assets/objects/' + part[1] + '.webp');
console.log('Redwood co-op theme assets, native panel art, widget paths and six distinct previews match the installed app contracts.');

