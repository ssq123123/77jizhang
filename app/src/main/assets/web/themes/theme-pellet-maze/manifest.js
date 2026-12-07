'use strict';

{
  const id = 'theme-pellet-maze', root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '黄金豆走廊与月度钱袋', ledger: '白瓷账页与分类圆章', manual: '记一笔与果冻键盘',
    plans: '樱桃心愿罐与缴费日程', settings: '我的装扮与工具', picker: '账单月份选择器'
  };
  const profile = {
    '#profile-assets-entry': 'entries/budget', '#profile-recognition-entry': 'objects/scan',
    '#profile-invite-entry': 'objects/invite', '#profile-memory-lane': 'objects/camera',
    '#backup': 'objects/travel-case', '#profile-theme': 'objects/ghost-pink', '.profile-haptics-row': 'objects/haptic',
    '#profile-app-lock': 'objects/privacy-lock', '#profile-privacy': 'privacy-shield',
    '#profile-feedback': 'objects/email', '#profile-about': 'objects/widget-mark'
  };
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };
  const art = name => root + 'assets/' + name + '.webp';
  const homeArt = name => root + 'assets/home-arcade/' + name + '.webp';
  function image(name) {
    const img = document.createElement('img');
    img.src = art(name); img.alt = ''; img.draggable = false;
    return img;
  }
  function homeImage(name, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = homeArt(name); img.alt = ''; img.draggable = false;
    return img;
  }
  function syncArcadeRail(rail) {
    if (!rail) return;
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    chip.dataset.railQuery = '游戏币';
    const label = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
    if (label && label.textContent !== '吃豆攒满金库') label.textContent = '吃豆攒满金库';
  }
  function observeLiveArcadeRail() {
    const bind = () => {
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._pmRailObserver) return;
      syncArcadeRail(rail);
      const obs = new MutationObserver(() => syncArcadeRail(rail));
      obs.observe(rail, {childList: true, subtree: true});
      rail._pmRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, {once: true});
    } else {
      queueMicrotask(bind);
    }
  }

  // The shared view prints exact amounts but deliberately rounds and enlarges its old bars.
  // Project the amounts it actually settled (including month switches) without re-querying the book.
  class PelletMazePurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.alignLane());
      this.observer.observe(this, {childList: true});
      this.alignLane();
      observeLiveArcadeRail();
    }
    disconnectedCallback() { this.observer.disconnect(); }
    alignLane() {
      const lane = this.querySelector('.hub-ruler-wrap');
      if (!lane) return; // Unconfigured budgets and read failures have no scale.
      const amount = node => Number(node.textContent.replace(/[¥,]/g, ''));
      const limit = amount(this.querySelector('.hub-stage-total b'));
      const percent = node => Math.max(0, Math.min(100, 100 * amount(node) / limit));
      const used = percent(this.querySelector('.hub-story-row > span:first-child b'));
      lane.style.setProperty('--pm-used', used + '%');
      const reserved = this.querySelector('.hub-story-row > .is-sky b');
      if (reserved) lane.style.setProperty('--pm-reserved', Math.min(100 - used, percent(reserved)) + '%');
      // Keep the label on-screen, not the date pointer. The original pin clamps to 8–92%.
      lane.style.setProperty('--pm-day', lane.querySelector('.hub-pin-tag').textContent.match(/\d+%/)[0]);
    }
  }
  if (!customElements.get('pellet-maze-purse')) {
    customElements.define('pellet-maze-purse', PelletMazePurse);
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = base.shell(pages, assets);
    const dom = frame.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'pm-arcade-header';
      header.setAttribute('aria-hidden', 'true');
      header.append(
        homeImage('corridor-pacman', 'pm-corridor-sprite is-pacman'),
        homeImage('corridor-red', 'pm-corridor-sprite is-red'),
        homeImage('corridor-pink', 'pm-corridor-sprite is-pink'),
        homeImage('corridor-cyan', 'pm-corridor-sprite is-cyan'),
        homeImage('corridor-orange', 'pm-corridor-sprite is-orange')
      );
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年游戏币花多少」';

      syncArcadeRail(home.querySelector('#hub-quick-rail'));
    }

    for (const button of dom.querySelectorAll('#home button.hub-service')) {
      button.querySelector('.hub-icon').firstElementChild.replaceWith(homeImage(button.dataset.service));
    }

    const host = dom.getElementById('hub-month-budget'), purse = document.createElement('pellet-maze-purse');
    purse.id = host.id;
    purse.className = host.className;
    purse.dataset.steadyLabel = '满命通关 · 极稳';
    host.replaceWith(purse);

    for (const [selector, name] of Object.entries(profile)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      well.classList.add('pm-tool-icon'); well.replaceChildren(image(name));
    }

    // Preserve focusable actions and the measured #manual-add SVG launch anchor across all 5 nav buttons.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      sprite.setAttribute('width', '64');
      sprite.setAttribute('height', '64');
      sprite.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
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

    dom.getElementById('t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');
    observeLiveArcadeRail();
    return frame.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card pm-catalog'; card.tabIndex = 0; card.setAttribute('role', 'button');
    card.innerHTML = '<div class="pm-catalog-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    const hero = image('objects/hero'); hero.loading = 'lazy'; card.append(hero);
    return card;
  }
  LedgerThemes.register({
    ...base, id, root, extended: true, title: '黄金豆走廊与果冻四幽灵', shell, catalogCard,
    styles: [...base.styles, 'layout.css', 'maze.css', 'home.css', 'surfaces.css', 'home-arcade.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(k => [k, root + 'previews/' + k + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
      const material = document.getElementById('t2-dock-sub');
      if (material) material.textContent = '霓虹迷宫 · 果冻四色 · 金豆圆币';
    }
  });
}
