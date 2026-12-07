'use strict';

{
  const id = 'theme-21', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const bridgeArt = name => root + 'assets/bridge/' + name + '.webp';
  const scenes = {
    home: '账账的钱袋中枢', ledger: '收支审核单', picker: '按月查账',
    manual: '分类徽签与记账键盘', plans: '心愿与缴费计划', settings: '我的装扮与账本',
  };
  function art(src) {
    const img = document.createElement('img');
    img.src = src;
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const nodes = template.content;
    for (const tile of nodes.querySelectorAll('#home .hub-service')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(art(bridgeArt(tile.dataset.service)));
    }
    for (const tab of nodes.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this same SVG when the add button opens the entry sheet.
      const svg = tab.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const add = tab.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', bridgeArt('nav-' + (add ? 'add' : tab.dataset.tab)));
      svg.replaceChildren(image);
      if (add) {
        svg.insertAdjacentHTML('afterend', '<span>记一笔</span>');
        tab.setAttribute('aria-label', '记一笔');
      } else if (tab.dataset.tab === 'ledger') {
        tab.querySelector('.nav-face > span').textContent = '明细';
        tab.setAttribute('aria-label', '明细');
      }
    }
    const tools = {'profile-recognition-entry':'reimburse', 'profile-invite-entry':'gift', 'profile-memory-lane':'dossier', backup:'budget',
      'profile-theme':'jade', 'profile-app-lock':'cooling', 'profile-privacy':'stamp', 'profile-feedback':'mail', 'profile-about':'wishes'};
    for (const [key, name] of Object.entries(tools)) {
      const slot = nodes.querySelector('#' + key + ' > .profile-icon');
      if (slot) { slot.classList.add('ipc-object'); slot.replaceChildren(art(object(name))); }
    }
    const sticker = nodes.querySelector('#manual .manual-hero-swap-chip');
    sticker.textContent = '换徽签 ›';
    nodes.querySelector('#t2-sticker-title').textContent = '分类徽签';
    nodes.querySelector('#t2-rp-change').textContent = '换徽签 ›';
    nodes.querySelector('#t2-open-sticker-all').textContent = '全部徽签 ›';
    nodes.querySelector('#t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件皮肤');
    nodes.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="topaz_numby" aria-pressed="false"><i class="t2-w-skin-dot ipc-swatch" aria-hidden="true"></i><span>账账全息券</span><em class="t2-w-skin-vip">VIP</em></button>');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card ipc-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="ipc-ticket-title"><small>星际和平公司</small><strong data-theme-title></strong><span class="ipc-ticket-meta"><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b><em>查看预览 ›</em></span></div>';
    card.append(art(object('numby')));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '托帕与「账账」扑满', shell, catalogCard,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/ipc.css', 'foundation/bridge-home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
      const change = document.getElementById('t2-preview-customize');
      if (change && !change.hidden) change.textContent = '去换徽签 ›';
    },
  });
}
