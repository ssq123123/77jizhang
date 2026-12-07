'use strict';

{
  const id = 'theme-17';
  const root = 'themes/theme-17/';
  const base = LedgerThemes.layout('theme-2');
  const prop = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/island-home/' + name + '.webp';
  const tileArt = {
    books: 'leaf-ledger', budget: 'bell-sack', installment: 'gyroid', subscriptions: 'blue-ticket',
    calendar: 'leaf-calendar', gift: 'balloon-gift',
  };
  const nav = {
    home: homeArt('island-cottage'), ledger: homeArt('leaf-ledger'), manual: homeArt('bell-stump'),
    plans: prop('planner'), settings: homeArt('straw-hat'),
  };
  const captions = {
    home: '海岛钱袋、月预算与进行中账务', ledger: '岛民账本与收支明细', picker: '翻看账单月份',
    manual: '挑选分类贴纸，用岛屿键盘记一笔', plans: '缴费日历与心愿储蓄', settings: '个人账户与岛屿装扮',
  };

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const tree = template.content;
    for (const tile of tree.querySelectorAll('#home .hub-service')) {
      const service = tile.dataset.service;
      const img = document.createElement('img');
      img.alt = ''; img.draggable = false; img.src = tileArt[service] ? homeArt(tileArt[service]) : prop(service);
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(img);
    }
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the SVG node: the add-sheet transition measures it as its touch origin.
      const face = button.querySelector('.nav-face');
      const svg = face.querySelector('svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox','0 0 64 64');
      image.setAttribute('width', '64'); image.setAttribute('height', '64');
      image.setAttribute('href', nav[button.dataset.tab || 'manual']);
      svg.replaceChildren(image);
      if (button.id === 'manual-add') face.insertAdjacentHTML('beforeend', '<span>记一笔</span>');
      if (button.dataset.tab === 'ledger') {
        face.lastElementChild.textContent = '明细';
        button.setAttribute('aria-label', '账单明细');
      }
    }
    const bar = tree.querySelector('#t2-widget-skin-bar');
    bar.insertAdjacentHTML('beforeend', '<button type="button" class="t2-w-skin-pill" data-widget-skin="bells_island" aria-pressed="false"><i class="t2-w-skin-dot bells-dot" aria-hidden="true"></i><span>铃钱岛</span><em class="t2-w-skin-vip">VIP</em></button>');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card bells-island-card'; card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="bells-card-copy"><strong data-theme-title></strong><div><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div><span>查看预览 ›</span></div><img alt="" loading="lazy" src="' + prop('nook') + '">';
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, title: '动物森友会 · 狸克房贷与铃钱岛', extended: true, shell, catalogCard,
    styles: [...base.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/island.css', 'foundation/home.css'],
    preview: Object.fromEntries(Object.keys(captions).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = captions[scene];
    },
  });
}
