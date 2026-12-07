'use strict';

// Uses the running WebView asset server. No native bridge, account, ledger or entitlement is fabricated.
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const {createHash} = require('node:crypto');
const {chromium} = require('../tools/ui-checks/node_modules/playwright');
const root = path.resolve(__dirname,'../app/src/main/assets/web');
const origin = 'http://127.0.0.1:18765/web/';
const batch = ['willow-plumbob','grizzco-golden-egg','pellet-maze','coffee-jelly-flyer','daruma-coin-cart',
  'grapevine-gold-seed','pinegrove-honey-wages','marmalade-suitcase','redwood-coop-tote','bagend-arkenstone'];
const slots = ['home','ledger','manual','plans','settings','picker'];
const entries = ['books','aa','reimburse','budget','iou','installment','subscriptions','wishes','calendar','gift','gear','stats','credit','cooling'];
const requiredAssets = (sub, pattern) => fs.readdirSync(path.join(root,'themes/theme-2/assets',sub))
  .filter(n=>pattern.test(n)).map(n=>path.posix.join('assets',sub,n));
const common = [...requiredAssets('',/\.(webp|png|svg)$/),...requiredAssets('category-icons',/\.png$/),...requiredAssets('manual-entry',/\.webp$/),
  ...['widget-mark','widget-add','widget-voice','privacy-lock'].map(k=>'assets/objects/'+k+'.webp')];
async function main() {
  const draft = process.argv.includes('--candidate');
  const picks=process.argv.slice(2).filter(x=>!x.startsWith('--'));
  const ids=(picks.length?picks:batch).map(k=>{assert(batch.includes(k),k);return 'theme-'+k;});
  const browser=await chromium.launch({headless:true,executablePath:process.env.CHROMIUM_PATH||chromium.executablePath()});
  const page=await browser.newPage({viewport:{width:390,height:846}});
  await page.route('**/web/__dev/events',r=>r.abort());
  try {
    await page.goto(origin+'index.html',{waitUntil:'domcontentloaded'});
    await page.waitForFunction(()=>window.LedgerThemeSettings);
    const manifestErrors=[];
    page.on('pageerror',error=>manifestErrors.push(error.message));
    for(const id of ids) {
      const dir=path.join(root,'themes',id);
      const has=file=>assert(fs.existsSync(path.join(dir,file))&&fs.statSync(path.join(dir,file)).size>0,id+' missing '+file);
      ['manifest.js','catalog.css',...common].forEach(has);
      if(draft && !await page.evaluate(id=>LedgerThemes.list().some(t=>t.id===id),id)) {
        await page.addScriptTag({url:origin+'themes/'+id+'/manifest.js'});
      }
      const result=await page.evaluate(async({id,slots})=>{
        const matches=LedgerThemes.list().filter(t=>t.id===id);
        if(matches.length!==1)throw Error(id+' not uniquely registered');
        const pack=matches[0],base=LedgerThemes.layout(id),root='themes/'+id+'/';
        const dom=document.createElement('template');
        // The shared nested templates dispatch back to the selected pack. Render against its
        // real surface functions when inspecting a candidate from a different active theme.
        const {picker,component,overlay,asset,current,isExtended}=LedgerThemes;
        try {
          Object.assign(LedgerThemes,{picker:(k,...a)=>base.pickers[k](...a),component:(k,...a)=>base.components[k](...a),
            overlay:(k,...a)=>base.overlays[k](...a),asset:n=>root+'assets/'+n,current:()=>id,isExtended:()=>true});
          dom.innerHTML=base.shell(base.pages,root+'assets/');
        } finally {Object.assign(LedgerThemes,{picker,component,overlay,asset,current,isExtended});}
        const r=dom.content,card=pack.catalogCard();
        if(!card.querySelector('[data-theme-title]')||!card.querySelector('[data-theme-vip]')||!card.querySelector('[data-theme-current]'))throw Error(id+' catalog contract');
        const images=[];
        for (const key of slots) {
          const url=pack.preview[key],image=new Image();image.src=url;await image.decode();
          if(image.naturalWidth<200||image.naturalHeight<300)throw Error(id+' undersized '+key);
          if(!url.startsWith(root))throw Error(id+' borrowed '+key);
          images.push(url);
        }
        const refs=Array.from(r.querySelectorAll('img[src],image[href],use[href]')).map(n=>n.getAttribute('src')||n.getAttribute('href'));
        for(const n of card.querySelectorAll('img[src]'))refs.push(n.getAttribute('src'));
        if(!r.querySelector('#manual-add[aria-label] .nav-face svg')||r.querySelectorAll('#primary-navigation button').length!==5||!r.querySelector('#home .hub-badge'))throw Error(id+' missing control anchor');
        return {images,manifestCount:document.querySelectorAll('script[src="'+root+'manifest.js"]').length,
          catalogCount:document.querySelectorAll('link[href="'+root+'catalog.css"]').length,
          widgetCount:r.querySelectorAll('[data-widget-skin="'+id.slice(6).replaceAll('-','_')+'"]').length,
          refs:refs.filter(s=>s.startsWith(root)),styles:base.styles.map(s=>s.replace('../'+id+'/','')),
          entries:Array.from(r.querySelectorAll('#home .hub-service'),b=>b.dataset.service)};
      },{id,slots});
      assert.deepEqual(result.entries,entries);
      const hashes=result.images.map(s=>createHash('sha256').update(fs.readFileSync(path.join(root,s))).digest('hex'));
      assert.equal(new Set(hashes).size,slots.length,id+' duplicate scenes');
      for(const ref of result.refs)has(ref.slice(('themes/'+id+'/').length).split('#')[0]);
      for(const css of ['catalog.css',...result.styles.filter(s=>!s.startsWith('../'))]){
        has(css); const cssFile=path.join(dir,css);
        for(const match of fs.readFileSync(cssFile,'utf8').matchAll(/url\(\s*["']?([^\s"')]+)["']?\s*\)/g)){
          const ref=match[1];if(/^(?:data:|#)/.test(ref))continue;
          const clean=ref.split(/[?#]/)[0];
          const resolved=clean.startsWith('/web/')?path.join(root,clean.slice(5)):path.resolve(path.dirname(cssFile),clean);
          assert(fs.existsSync(resolved),id+' '+css+' -> '+ref);
        }
      }
      if(!draft){
        assert.equal(result.manifestCount,1,id+' manifest registration');
        assert.equal(result.catalogCount,1,id+' catalog stylesheet registration');
        assert.equal(result.widgetCount,1,id+' widget picker registration');
        await page.locator('#primary-navigation [data-tab=settings]').click();
        await page.locator('#profile-theme').click();
        const card=page.locator('#theme-list [data-theme="'+id+'"]');
        await card.click();
        assert.equal(await page.locator('#apply-theme').innerText(),'开通 VIP 解锁主题',id+' missing membership gate');
        for(const k of slots){
          const section=k==='picker'?'ledger':k;
          await page.locator('#theme-scenes [data-scene="'+section+'"]').click();
          if(k==='picker')await page.locator('[data-scene="picker"]').click();
          assert.equal(await page.locator('#theme-preview-image').evaluate(async img=>{await img.decode();return img.getAttribute('src');}),result.images[slots.indexOf(k)]);
        }
        await page.locator('#theme-preview-back').click();await page.locator('#themes-back').click();
      }
      console.log(id+': '+slots.length+' decoded scenes, '+result.entries.length+' live services, '+result.refs.length+' presentation references'+(draft?'':' and gated catalog navigation'));
    }
    assert.deepEqual(manifestErrors,[]);
  } finally {await browser.close();}
}
main().catch(err=>{console.error(err);process.exitCode=1;});

