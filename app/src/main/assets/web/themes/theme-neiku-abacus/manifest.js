'use strict';

{
  const id = 'theme-neiku-abacus';
  const pack = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = file => pack + 'assets/' + file + '.webp';
  const homeArt = file => pack + 'assets/home-neiku/' + file + '.webp';
  const scenes = {
    home: '红枫廊桥与内库钱袋', ledger: '朱栏线装账簿', manual: '木珠算盘与分类印签',
    plans: '心愿存匣与缴费签', settings: '内库账房与私印', picker: '账簿月份签'
  };
  const menu = {
    '#profile-recognition-entry': 'jade-tally', '#profile-invite-entry': 'silk-gift',
    '#profile-assets-entry': 'treasury', '#profile-memory-lane': 'journal',
    '#backup': 'edict', '#profile-theme': 'robe', '.profile-haptics-row': 'bead-row',
    '#profile-app-lock': 'brass-lock', '#profile-privacy': 'inkstone',
    '#profile-feedback': 'pigeon', '#profile-about': 'counting-house'
  };
  const navArt = {
    home: ['nav-home', '首页', 180, 106], ledger: ['nav-ledger', '明细', 145, 91],
    manual: ['nav-add', '记一笔', 202, 187], plans: ['nav-plans', '计划', 124, 102],
    settings: ['nav-settings', '我的', 118, 112]
  };

  function piece(name) {
    const image = document.createElement('img');
    image.src = art('objects/' + name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function homeImage(name, cls = '') {
    const image = document.createElement('img');
    if (cls) image.className = cls;
    image.src = homeArt(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function syncNeikuRail(rail) {
    if (!rail) return;
    // The first chip may change to a live pending item; only the last query is themed.
    const chip = rail.querySelector('.hub-rail-chip:last-child');
    if (!chip) return;
    chip.dataset.railQuery = '内库';
    const label = chip.querySelector('.hub-rail-face > span');
    if (label.textContent !== '内库亏空？不存在的！') label.textContent = '内库亏空？不存在的！';
  }

  class NeikuQuickRail extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => syncNeikuRail(this));
      this.observer.observe(this, {childList: true});
      syncNeikuRail(this);
    }
    disconnectedCallback() {
      this.observer.disconnect();
    }
  }
  if (!customElements.get('neiku-quick-rail')) customElements.define('neiku-quick-rail', NeikuQuickRail);

  class NeikuAbacusPurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.finishStage());
      this.observer.observe(this, {childList: true});
      this.sizeObserver = new ResizeObserver(() => this.fitFigures());
      this.sizeObserver.observe(this);
      this.finishStage();
      document.fonts.ready.then(() => { if (this.isConnected) this.fitFigures(); });
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
      this.sizeObserver.disconnect();
    }
    finishStage() {
      const hero = this.querySelector('.hub-clay-art, .hub-unconf-art');
      if (hero) hero.src = homeArt('cockpit-hero');
      for (const figure of this.querySelectorAll('.hub-hero-figure, .hub-safe-val')) {
        figure.style.setProperty('--nk-characters', figure.textContent.length);
      }
      const track = this.querySelector('.hub-ruler-track');
      if (track && !track.querySelector('.nk-rod-lane')) {
        const strand = document.createElement('span');
        strand.className = 'nk-rod-lane';
        strand.append(...track.children);
        track.append(strand);
      }
      // The shared formatter suppresses whole-yuan cents in the summary only.
      const spent = this.querySelector('.hub-story-row > span:first-child b');
      if (spent && !spent.textContent.includes('.')) spent.append('.00');
      const counts = this.querySelector('.hub-story-row > span:last-child');
      if (counts && !counts.childElementCount) counts.textContent = counts.textContent.replace(/(共|剩) (\d+) (笔|天)/g, '$1$2$3');
      this.fitFigures();
    }
    fitFigures() {
      // Android serif metrics can be wider than desktop even for the same amount.
      // Measure the actual glyphs, not the clamped flex box or a formatted currency estimate.
      const range = document.createRange();
      for (const figure of this.querySelectorAll('.hub-hero-figure, .hub-safe-val')) {
        range.selectNodeContents(figure);
        const ink = range.getBoundingClientRect().width;
        if (!ink) continue;
        const slot = figure.parentElement.getBoundingClientRect().width;
        const available = slot * (figure.matches('.hub-safe-val') ? .90 : .92);
        const old = Number(figure.style.getPropertyValue('--nk-fit') || 1);
        const scale = Math.min(1, available * old / ink);
        if (Math.abs(scale - old) > .002) figure.style.setProperty('--nk-fit', scale.toFixed(4));
      }
    }
  }
  if (!customElements.get('neiku-abacus-purse')) {
    customElements.define('neiku-abacus-purse', NeikuAbacusPurse);
  }

  function settings(assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.pages.settings(assets);
    for (const [selector, name] of Object.entries(menu)) {
      const well = frame.content.querySelector(selector + ' > .profile-icon');
      well.classList.add('nk-menu-piece');
      well.replaceChildren(piece(name));
    }
    return frame.innerHTML;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'nk-treasury-header';
      header.setAttribute('role', 'img');
      header.setAttribute('aria-label', '内库重地，庆余年·内库皇家算盘与银票局');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年内库茶酒进项几多银」';

      const originalRail = home.querySelector('#hub-quick-rail');
      const rail = document.createElement('neiku-quick-rail');
      for (const {name, value} of originalRail.attributes) rail.setAttribute(name, value);
      rail.append(...originalRail.childNodes);
      originalRail.replaceWith(rail);

      const feed = home.querySelector('#hub-feed');
      const motto = document.createElement('p');
      motto.className = 'nk-motto';
      motto.textContent = '江南商号玻璃胰子分红储蓄 · 算珠一拨天下银钱尽在掌握';
      feed.before(motto);
      const actions = home.querySelector('#hub-crown-actions');
      actions.prepend(home.querySelector('#hub-live-pill'));
      feed.after(actions);

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        // Preserve any second child such as the live .hub-badge count.
        tile.querySelector('.hub-icon').firstElementChild.replaceWith(homeImage(tile.dataset.service));
      }

      const host = dom.getElementById('hub-month-budget');
      if (host) {
        const purse = document.createElement('neiku-abacus-purse');
        purse.id = host.id;
        purse.className = host.className;
        purse.dataset.steadyLabel = '内库充盈·国泰民安';
        host.replaceWith(purse);
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      const [file, title, w, h] = navArt[button.id === 'manual-add' ? 'manual' : button.dataset.tab];
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      sprite.setAttribute('width', w);
      sprite.setAttribute('height', h);
      sprite.setAttribute('preserveAspectRatio', file === 'nav-add' ? 'xMinYMax meet' : 'xMidYMax meet');
      sprite.setAttribute('href', homeArt(file));
      svg.replaceChildren(sprite);
      const label = svg.nextElementSibling || document.createElement('span');
      if (!label.parentNode) svg.after(label);
      label.textContent = title;
      button.setAttribute('aria-label', title);
    }

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.className = 'theme-card neiku-catalog-card';
    card.innerHTML = '<div class="neiku-catalog-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    const pieceImg = document.createElement('img');
    pieceImg.src = art('purse-and-abacus');
    pieceImg.alt = '';
    pieceImg.draggable = false;
    card.append(pieceImg);
    return card;
  }

  LedgerThemes.register({
    ...layout,
    id,
    title: '庆余年',
    extended: true,
    root: pack,
    pages: {...layout.pages, settings},
    shell,
    styles: [...layout.styles, 'theme-two-layout.css', 'counting-house.css', 'home.css', 'home-neiku.css'],
    catalogCard,
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, pack + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    },
    postedNotice(text) {
      const row = document.createDocumentFragment();
      const stamp = piece('cinnabar');
      stamp.className = 'nk-posted-seal';
      row.append(stamp, document.createTextNode(text));
      return row;
    }
  });
}
