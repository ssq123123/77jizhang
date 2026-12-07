'use strict';

{
  const id = 'theme-8';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/items/' + name + '.webp';
  const homeArt = name => root + 'assets/home-rift/' + name;
  const scenes = {
    home: '峡谷商店与月度钱袋', ledger: '符文账簿与逐笔收支', manual: '道具分类与记账键盘',
    plans: '心愿储蓄与缴费计划', settings: '召唤师与本机装扮', picker: '账簿月份选择',
  };
  const nav = {home: 'nav-home.webp', ledger: 'nav-ledger.webp', plans: 'nav-plans.webp', settings: 'nav-settings.webp'};
  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const home = template.content.querySelector('#home');
    const sanctum = document.createElement('div');
    sanctum.className = 'rift-sanctum';
    sanctum.setAttribute('aria-hidden', 'true');
    home.prepend(sanctum);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年皮肤点券多少」';

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '发育与节奏极稳';

    for (const tile of home.querySelectorAll('[data-service]')) {
      const key = tile.dataset.service;
      const isPrimary = Boolean(tile.closest('.hub-primary'));
      const img = document.createElement('img');
      img.src = homeArt((isPrimary ? 'pedestal-' : '') + key + '.webp');
      img.alt = '';
      img.draggable = false;
      tile.querySelector('.hub-icon > :first-child').replaceWith(img);
    }
    // Keep the original SVG box: the record-sheet transition measures it as its origin.
    for (const button of template.content.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      sprite.setAttribute('width', '64');
      sprite.setAttribute('height', '64');
      sprite.setAttribute('href', homeArt(isManual ? 'nav-add.webp' : nav[button.dataset.tab]));
      svg.replaceChildren(sprite);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }
    template.content.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('afterbegin',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="rift_shop" aria-pressed="false">' +
      '<i class="t2-w-skin-dot rift-skin-dot" aria-hidden="true"></i><span>峡谷商店</span><em class="t2-w-skin-vip">VIP</em></button>');
    // Secondary edge-to-edge pages also sit under the OS's white status icons.
    document.addEventListener('DOMContentLoaded', () => {
      const tint = screenId => {
        const screen = document.getElementById(screenId);
        document.documentElement.classList.toggle('rift-edge-paper', !screen.dataset.navTab && usesEdgeChrome(screen));
      };
      LedgerLifecycle.on('page', ({id}) => tint(id));
      tint(page);
    }, {once:true});
    return template.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card rift-catalog-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="rift-catalog-copy"><small>峡谷商店</small><strong data-theme-title></strong>' +
      '<span class="rift-catalog-tag"><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b>' +
      '<b data-theme-available hidden>可用</b></span><span class="rift-catalog-link">查看预览 ›</span></div>' +
      '<img class="rift-catalog-art" src="' + art('teemo-ward') + '" alt="" loading="lazy">';
    return card;
  }
  LedgerThemes.register({
    ...layout, id, root, title: '英雄联盟', shell, extended: true, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/rift.css', 'foundation/home-rift.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
  });
}
