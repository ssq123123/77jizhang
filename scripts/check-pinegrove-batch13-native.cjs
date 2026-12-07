'use strict';

// Check the exact pack assets used by the Android renderer, picker, privacy and panel contracts.
const fs = require('node:fs');
const path = require('node:path');
const main = path.resolve(__dirname, '../app/src/main');
const dir = path.join(main, 'assets/web/themes');
const java = path.join(main, 'java/net/ankio/ledger');
const expected = [
  ['willow-plumbob','WillowPlumbob'], ['grizzco-golden-egg','GrizzcoGoldenEgg'],
  ['pellet-maze','PelletMaze'], ['coffee-jelly-flyer','CoffeeJellyFlyer'],
  ['daruma-coin-cart','DarumaCoinCart'], ['grapevine-gold-seed','GrapevineGoldSeed'],
  ['pinegrove-honey-wages','PinegroveHoneyWages'], ['marmalade-suitcase','MarmaladeSuitcase'],
  ['redwood-coop-tote','RedwoodCoopTote'], ['bagend-arkenstone','BagendArkenstone'],
];
const src = f => fs.readFileSync(f, 'utf8');
const cats = fs.readdirSync(path.join(dir,'theme-2/assets/category-icons')).filter(f=>f.endsWith('.png'));
const registry = src(path.join(java,'ui/theme/AppAppearance.kt'));
const locks = src(path.join(java,'ui/AppPrivacyLock.kt'));
const categories = src(path.join(java,'data/CategoryIcons.kt'));
const widgets = src(path.join(java,'ui/widget/WidgetSharedSupport.kt'));
const styles = new Set(fs.readdirSync(path.join(main,'res/values')).filter(n=>n.endsWith('.xml')).flatMap(n=>
  [...src(path.join(main,'res/values',n)).matchAll(/<style\s+name="([^"]+)"/g)].map(m=>m[1])));
const input = process.argv.slice(2), assetsOnly = input.includes('--assets');
let failed = false;
for (const [slug, object] of expected) {
  if (input.some(s=>s.startsWith('theme-')) && !input.includes('theme-'+slug)) continue;
  try {
    const id = 'theme-'+slug, widget = slug.replaceAll('-','_'), pkg = slug.replaceAll('-','');
    const klass = object+'Appearance', root = path.join(dir,id,'assets');
    const kt = src(path.join(java,'ui/theme',pkg,klass+'.kt'));
    const requireIt = (test, message) => { if (!test) throw Error(message); };
    requireIt(kt.includes('object '+klass+' : NativeAppearance') && kt.includes('"'+id+'"'), 'Appearance ID');
    for (const [,style] of kt.matchAll(/R\.style\.(\w+)/g)) requireIt(styles.has(style),'style: '+style);
    const parts = new Set(['objects/widget-mark.webp','objects/widget-add.webp','objects/widget-voice.webp','objects/privacy-lock.webp',...cats.map(f=>'category-icons/'+f)]);
    const base = kt.includes('/assets/objects/$') ? 'objects/' : '';
    for (const line of kt.split('\n').filter(s=>s.includes('-> "')||s.includes('if (loading)')||/bitmap\(context, "|art\(context, "/.test(s))) {
      for (const [,part] of line.matchAll(/"([a-z][a-z0-9/-]+)"/g)) parts.add(base+part+'.webp');
    }
    for (const part of parts) {
      const bytes=fs.readFileSync(path.join(root,part));
      requireIt(part.endsWith('.webp') ? bytes.toString('ascii',8,12)==='WEBP' : bytes.readUInt32BE()===0x89504e47,part);
    }
    if (!assetsOnly) {
      requireIt(registry.includes('import net.ankio.ledger.ui.theme.'+pkg+'.'+klass) && registry.slice(registry.indexOf('private val themes = listOf(')).includes(klass+','), 'appearance registration');
      requireIt(locks.includes('"'+id+'" to "objects/privacy-lock.webp"'), 'lock/review registration');
      requireIt(categories.slice(0,categories.indexOf('private val digestPattern')).includes('"'+id+'"'), 'category registration');
      const row=widgets.match(new RegExp('\\b'+widget.toUpperCase()+'\\(([\\s\\S]*?)\\n    \\),'))?.[1];
      requireIt(row?.includes('id = "'+widget+'"') && row.includes('themePack = "'+id+'"') && row.includes('vipOnly = true'), 'widget registration');
    }
    console.log(id+' OK');
  } catch (error) { failed=true; console.error('theme-'+slug+': '+error.message); }
}
process.exitCode = failed ? 1 : 0;
