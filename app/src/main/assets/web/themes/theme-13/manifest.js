'use strict';

{
  const id = 'theme-13';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const centerArt = name => root + 'assets/center-home/' + name;
  const scenes = {
    home: '精灵中心服务台与本月预算', ledger: '图鉴账本与收支明细', picker: '账单月份选择',
    manual: '分类图鉴与记账键盘', plans: '缴费计划与心愿储蓄', settings: '我的账本与装扮',
  };

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const nodes = template.content;
    const lobby = document.createElement('div');
    lobby.className = 'pc-reception';
    lobby.setAttribute('aria-hidden', 'true');
    nodes.querySelector('#home').prepend(lobby);
    for (const button of nodes.querySelectorAll('#home .hub-service')) {
      const key = button.dataset.service;
      const currentArt = button.querySelector('.hub-icon').firstElementChild;
      if (button.closest('.hub-primary')) {
        const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
        svg.setAttribute('viewBox', '0 0 104 90');
        svg.setAttribute('aria-hidden', 'true');
        const use = document.createElementNS(svg.namespaceURI, 'use');
        use.setAttribute('href', centerArt('pods.svg#' + key));
        svg.append(use);
        currentArt.replaceWith(svg);
      } else {
        const img = document.createElement('img');
        img.alt = '';
        img.draggable = false;
        img.src = centerArt(key + '.webp');
        currentArt.replaceWith(img);
      }
    }
    for (const button of nodes.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the measured SVG in place: it is also the record sheet's motion origin.
      const glyph = button.querySelector('svg');
      const img = document.createElementNS(glyph.namespaceURI, 'image');
      glyph.setAttribute('viewBox', '0 0 64 64');
      img.setAttribute('width', '64');
      img.setAttribute('height', '64');
      const manual = button.id === 'manual-add';
      img.setAttribute('href', centerArt(manual ? 'capture-button.svg' : 'nav-' + button.dataset.tab + '.svg'));
      glyph.replaceChildren(img);
      if (manual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        glyph.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        glyph.nextElementSibling.textContent = '明细';
      }
    }
    nodes.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('afterbegin',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="pokemon_center" aria-pressed="false"><i class="t2-w-skin-dot pc-skin-dot" aria-hidden="true"></i><span>精灵中心</span><em class="t2-w-skin-vip">VIP</em></button>');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card pc-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="pc-card-info"><strong data-theme-title></strong><span class="pc-card-tags"><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><span>查看预览 ›</span></div><img alt="" loading="lazy" src="' + centerArt('recovery.svg') + '">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '宝可梦 Pokémon · 精灵中心', extended: true, shell, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/center.css', 'foundation/pokedex-home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
  });
}
