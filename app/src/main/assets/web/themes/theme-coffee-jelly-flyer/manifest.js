'use strict';

{
  const id = 'theme-coffee-jelly-flyer';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '校园比价与月度钱袋', ledger: '传单票根明细', manual: '分类票签与薄荷记账键',
    plans: '兑换券与缴费日程', settings: '我的校园手册', picker: '账单月份索引'
  };
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'scan', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'gear', backup: 'books', 'profile-theme': 'wishes',
    'profile-app-lock': 'privacy-lock', 'profile-privacy': 'privacy-lock',
    'profile-feedback': 'receipt', 'profile-about': 'widget-mark'
  };
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };

  function picture(key) {
    const img = document.createElement('img');
    img.src = root + 'assets/objects/' + key + '.webp';
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeArtPath(file) {
    return root + 'assets/home-hd/' + file;
  }

  function homePicture(key, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = homeArtPath(key.includes('.') ? key : key + '.webp');
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncJellyRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const chip = chips[2];
    if (!chip) return;
    if (chip.dataset.railQuery !== '咖啡果冻') chip.dataset.railQuery = '咖啡果冻';
    const label = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
    const target = '呀嘞呀嘞 · 绝不超支1日元';
    if (label && label.textContent !== target) label.textContent = target;
  }

  function observeLiveJellyRail() {
    const bind = () => {
      if (window.LedgerThemes?.current?.() !== id) return;
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._cjfRailObserver) return;
      syncJellyRail(rail);
      const obs = new MutationObserver(() => {
        if (window.LedgerThemes?.current?.() === id) syncJellyRail(rail);
      });
      obs.observe(rail, { childList: true, subtree: true });
      rail._cjfRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  class CoffeeJellyPurse extends HTMLElement {
    connectedCallback() {
      this._syncing = false;
      this.observer = new MutationObserver(() => {
        if (!this._syncing) this.enhanceCockpit();
      });
      this.observer.observe(this, { childList: true });
      this.enhanceCockpit();
      observeLiveJellyRail();
    }

    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }

    enhanceCockpit() {
      if (window.LedgerThemes?.current?.() !== id) return;
      const btn = this.querySelector('.hub-stage-btn:not(.is-unconfigured)');
      if (!btn) return;
      this._syncing = true;
      try {
        // 1. Live coffee jelly equivalence (¥2,882.00 / 2.98 = 967 jellies)
        const heroFig = btn.querySelector('.hub-hero-figure');
        const isDanger = heroFig?.classList.contains('is-danger');
        const rawNum = Number((heroFig?.textContent || '0').replace(/[^0-9.]/g, '')) || 0;
        const leftCents = isDanger ? 0 : Math.round(rawNum * 100);
        const jellyCount = Math.max(0, Math.floor(leftCents / 298));

        const cluster = btn.querySelector('.hub-safe-cluster');
        if (cluster) {
          let badge = cluster.querySelector('.cjf-jelly-equiv');
          if (!badge) {
            badge = document.createElement('span');
            badge.className = 'cjf-jelly-equiv';
            badge.setAttribute('aria-hidden', 'true');
            badge.innerHTML = '<i class="cjf-sparkle">✦</i><i class="cjf-sparkle is-sm">✦</i><b class="cjf-jelly-num"></b>';
            cluster.append(badge);
          }
          const numNode = badge.querySelector('.cjf-jelly-num');
          const txt = `≈ ${jellyCount}个果冻`;
          if (numNode && numNode.textContent !== txt) numNode.textContent = txt;
        }

        // 2. Painted @3x 10-slot brushed-silver coffee jelly tray with 3D silver spoon
        const track = btn.querySelector('.hub-ruler-track');
        if (track && !track.querySelector('.cjf-jelly-tray-art')) {
          const trayImg = homePicture('jelly-tray.webp', 'cjf-jelly-tray-art');
          track.append(trayImg);
        }
      } finally {
        this._syncing = false;
      }
    }
  }

  if (!customElements.get('coffee-jelly-purse')) {
    customElements.define('coffee-jelly-purse', CoffeeJellyPurse);
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const dom = tpl.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'cjf-hd-header';
      header.setAttribute('aria-hidden', 'true');
      header.append(
        homePicture('header-scene.webp', 'cjf-hd-scene'),
        homePicture('header-decor.svg', 'cjf-hd-decor')
      );
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「这杯甜品折合几个咖啡果冻」';
      }

      syncJellyRail(home.querySelector('#hub-quick-rail'));
    }

    for (const entry of dom.querySelectorAll('#home .hub-service')) {
      entry.querySelector('.hub-icon').firstElementChild.replaceWith(homePicture(entry.dataset.service));
    }

    const host = dom.getElementById('hub-month-budget');
    if (host) {
      const purse = document.createElement('coffee-jelly-purse');
      purse.id = host.id;
      purse.className = host.className;
      purse.dataset.steadyLabel = '心灵感应 · 零误差';
      host.replaceWith(purse);
    }

    for (const [entry, key] of Object.entries(profile)) {
      const slot = dom.getElementById(entry).querySelector('.profile-icon');
      slot.classList.add('cjf-sticker');
      slot.replaceChildren(picture(key));
    }
    const haptics = dom.querySelector('.profile-haptics-row > .profile-icon');
    haptics.classList.add('cjf-sticker');
    haptics.replaceChildren(picture('widget-voice'));

    // Preserve focusable actions and FluidMotion's measured #manual-add .nav-face > svg launch anchor across all 5 nav buttons.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      sprite.setAttribute('width', '64');
      sprite.setAttribute('height', '64');
      sprite.setAttribute('href', homeArtPath((isManual ? 'nav-manual' : navIcons[button.dataset.tab]) + '.webp'));
      svg.replaceChildren(sprite);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    dom.getElementById('t2-sticker-title').textContent = '分类票签';
    dom.getElementById('t2-rp-change').textContent = '换票签 ›';
    observeLiveJellyRail();
    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card cjf-catalog';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    const dessert = picture('widget-mark');
    dessert.loading = 'lazy';
    card.append(dessert);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '298日元咖啡果冻精算师', shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'stationery.css', 'home.css', 'inner.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const receipt = document.createDocumentFragment();
      const stamp = picture('receipt');
      stamp.className = 'cjf-posted';
      receipt.append(stamp, document.createTextNode(text));
      return receipt;
    }
  });
}
