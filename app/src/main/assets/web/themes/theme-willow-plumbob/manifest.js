'use strict';

{
  const id = 'theme-willow-plumbob';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const url = name => root + 'assets/' + name;
  const simsUrl = name => root + 'assets/home-sims/' + name;
  const scenes = {
    home: '模拟建造微缩客厅与绿水晶钱袋', ledger: '窗边账簿与逐日收支', manual: '白瓷数字键与分类玻璃牌',
    plans: '星愿瓶与桌历', settings: '柳溪住户的门廊', picker: '账簿的月份索引'
  };
  const profileObjects = {
    'profile-assets-entry': 'moneybag', 'profile-recognition-entry': 'scanner', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'camera', backup: 'archive', 'profile-theme': 'widget-mark', 'profile-app-lock': 'privacy-lock',
    'profile-privacy': 'privacy-lock', 'profile-feedback': 'mailbox', 'profile-about': 'cottage'
  };
  const navLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的'
  };

  function picture(file) {
    const img = document.createElement('img');
    img.src = url(file);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function simsPicture(file, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = simsUrl(file);
    img.alt = '';
    img.draggable = false;
    img.width = 512;
    img.height = 512;
    return img;
  }

  function syncWillowRail(rail) {
    if (!rail) return;
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    chip.dataset.railQuery = '建造梦想小窝';
    const spans = chip.querySelectorAll('.hub-rail-face span');
    const label = spans.length ? spans[spans.length - 1] : chip.querySelector('span');
    if (label && label.textContent !== '建造梦想小窝') {
      label.textContent = '建造梦想小窝';
    }
  }

  function observeLiveWillowRail() {
    const bind = () => {
      if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._willowRailObserver) return;
      syncWillowRail(rail);
      const obs = new MutationObserver(() => {
        if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
        syncWillowRail(rail);
      });
      obs.observe(rail, { childList: true, subtree: true });
      rail._willowRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  class WillowPlumbobPurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.alignMoodBar());
      this.observer.observe(this, { childList: true });
      this.alignMoodBar();
      observeLiveWillowRail();
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
    alignMoodBar() {
      const lane = this.querySelector('.hub-ruler-wrap');
      if (!lane) return;
      const amount = node => node ? Number(node.textContent.replace(/[¥,\s]/g, '')) : 0;
      const limit = amount(this.querySelector('.hub-stage-total b'));
      const used = amount(this.querySelector('.hub-story-row > span:first-child b'));
      if (limit > 0) {
        const vitality = Math.max(8, Math.min(100, (100 * Math.max(0, limit - used)) / limit));
        lane.style.setProperty('--sims-mood-fill', vitality.toFixed(1) + '%');
        this.querySelector('.hub-story-row > span:first-child b').textContent = '¥' + used.toLocaleString('zh-CN', {
          minimumFractionDigits: 2, maximumFractionDigits: 2
        });
        // Theme presentation rounds the calendar label without changing shared budget calculations.
        const now = new Date();
        const days = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate();
        const progress = Math.round(100 * now.getDate() / days);
        lane.querySelector('.hub-pin-tag').textContent = '今日 ' + progress + '%';
        lane.querySelector('.hub-ruler-track').setAttribute('aria-label',
          '预算已用 ' + Math.round(100 * Math.max(0, used) / limit) + '%，本月时间进度 ' + progress + '%');
      }
    }
  }
  if (!customElements.get('willow-plumbob-purse')) {
    customElements.define('willow-plumbob-purse', WillowPlumbobPurse);
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'willow-build-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 输入「motherlode」查余额';
      }

      syncWillowRail(home.querySelector('#hub-quick-rail'));
    }

    for (const button of dom.querySelectorAll('#home button.hub-service')) {
      // Replace only the illustration: the live reimbursement count (#hub-reimburse-count) is its sibling.
      button.querySelector('.hub-icon').firstElementChild.replaceWith(simsPicture(button.dataset.service + '.webp'));
    }

    const host = dom.getElementById('hub-month-budget');
    if (host) {
      const purse = document.createElement('willow-plumbob-purse');
      purse.id = host.id;
      purse.className = host.className;
      purse.dataset.steadyLabel = '心情极佳 · 财务充裕';
      host.replaceWith(purse);
    }

    for (const [key, file] of Object.entries(profileObjects)) {
      dom.querySelector('#' + key + ' > .profile-icon').replaceChildren(picture('objects/' + file + '.webp'));
    }
    dom.querySelector('.profile-haptics-row > .profile-icon').replaceChildren(picture('objects/haptic.webp'));

    // FluidMotion measures #manual-add .nav-face > svg. Keep <svg> inside every .nav-face across all 5 nav buttons.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const ns = svg.namespaceURI;
      const isManual = button.id === 'manual-add';
      const size = isManual ? '140' : '96';
      const icon = document.createElementNS(ns, 'image');
      svg.setAttribute('viewBox', '0 0 ' + size + ' ' + size);
      icon.setAttribute('href', simsUrl(isManual ? 'nav-manual.webp' : 'nav-' + button.dataset.tab + '.webp'));
      icon.setAttribute('width', size);
      icon.setAttribute('height', size);
      svg.replaceChildren(icon);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else {
        const text = navLabels[button.dataset.tab];
        if (text) {
          button.setAttribute('aria-label', text);
          const span = button.querySelector('.nav-face > span');
          if (span) span.textContent = text;
        }
      }
    }

    observeLiveWillowRail();
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card willow-catalog';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="willow-catalog-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    const key = picture('entries/budget.webp');
    key.loading = 'lazy';
    card.append(key);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '柳溪绿水晶与 motherlode', shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'materials.css', 'rooms.css', 'home.css', 'home-sims.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = scenes[key];
    }
  });
}
