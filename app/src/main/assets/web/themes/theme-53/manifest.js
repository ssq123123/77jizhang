'use strict';

{
  const id = 'theme-53';
  const root = 'themes/theme-53/';
  const base = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-subway/' + name + '.webp';
  const scenes = {
    home: '站台钱袋与服务入口', ledger: '收支账单', manual: '记一笔与车票键盘',
    plans: '心愿与缴费计划', settings: '我的账本与装扮', picker: '账单月份选择',
  };
  const profileArt = {
    'profile-recognition-entry': 'camera', 'profile-invite-entry': 'present', 'profile-assets-entry': 'budget',
    'profile-memory-lane': 'map', backup: 'books', 'profile-theme': 'gear', 'profile-app-lock': 'lock',
    'profile-privacy': 'lock', 'profile-feedback': 'microphone', 'profile-about': 'platform',
  };
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings',
  };

  function sticker(name) {
    const img = document.createElement('img');
    img.src = art(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeSticker(name, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = homeArt(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncSubwayRail(rail) {
    if (!rail) return;
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    if (chip.dataset.railQuery !== '吸金磁铁') chip.dataset.railQuery = '吸金磁铁';
    const label = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
    if (label && label.textContent !== '开启吸金磁铁') label.textContent = '开启吸金磁铁';
  }

  function observeLiveSubwayRail() {
    const bind = () => {
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._rail53Observer) return;
      syncSubwayRail(rail);
      const obs = new MutationObserver(() => syncSubwayRail(rail));
      obs.observe(rail, { childList: true, subtree: true });
      rail._rail53Observer = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  class SubwayMagnetPurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.alignTrack());
      this.observer.observe(this, { childList: true });
      this.alignTrack();
      observeLiveSubwayRail();
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
    alignTrack() {
      const lane = this.querySelector('.hub-ruler-wrap');
      if (!lane) return;
      const hero = this.querySelector('.hub-clay-art');
      if (hero) hero.src = homeArt('skateboard-magnet-hero');
      const amount = node => (node ? Number(node.textContent.replace(/[¥,]/g, '')) : 0);
      const limitNode = this.querySelector('.hub-stage-total b');
      const spentNode = this.querySelector('.hub-story-row > span:first-child b');
      const limit = amount(limitNode);
      if (limit > 0 && spentNode) {
        const used = Math.max(0, Math.min(100, (100 * amount(spentNode)) / limit));
        lane.style.setProperty('--s53-used', used + '%');
        const reservedNode = this.querySelector('.hub-story-row > .is-sky b');
        if (reservedNode) {
          const resPct = Math.max(0, Math.min(100 - used, (100 * amount(reservedNode)) / limit));
          lane.style.setProperty('--s53-reserved', resPct + '%');
        }
      }
      const tag = lane.querySelector('.hub-pin-tag');
      const m = tag && tag.textContent.match(/(\d+)%/);
      if (m) {
        const pct = Math.max(10, Math.min(88, Number(m[1])));
        lane.style.setProperty('--s53-day', pct + '%');
      }
    }
  }
  if (!customElements.get('subway-magnet-purse')) {
    customElements.define('subway-magnet-purse', SubwayMagnetPurse);
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'rail53-tracks-header';
      header.setAttribute('aria-hidden', 'true');
      const panorama = homeSticker('subway-tracks-header');
      panorama.width = 1440;
      panorama.height = 432;
      panorama.fetchPriority = 'high';
      panorama.decoding = 'async';
      header.append(panorama);
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年潮鞋运动花多少」';

      syncSubwayRail(home.querySelector('#hub-quick-rail'));
    }

    for (const button of dom.querySelectorAll('#home .hub-service[data-service]')) {
      // Keep the count badge (#hub-reimburse-count), button and accessible label owned by the real home controller.
      button.querySelector('.hub-icon').firstElementChild.replaceWith(homeSticker(button.dataset.service));
    }

    const host = dom.getElementById('hub-month-budget');
    if (host) {
      const purse = document.createElement('subway-magnet-purse');
      purse.id = host.id;
      purse.className = host.className;
      purse.dataset.steadyLabel = '双倍金币·冲刺极稳';
      host.replaceWith(purse);
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const img = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      const isWide = isManual || button.dataset.tab === 'settings';
      svg.setAttribute('viewBox', isWide ? '0 0 128 100' : '0 0 64 64');
      img.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      img.setAttribute('width', isWide ? '128' : '64');
      img.setAttribute('height', isWide ? '100' : '64');
      svg.replaceChildren(img);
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

    for (const [key, name] of Object.entries(profileArt)) {
      const mark = dom.querySelector('#' + key + ' > .profile-icon');
      if (mark) { mark.classList.add('rail53-sticker'); mark.replaceChildren(sticker(name)); }
    }

    observeLiveSubwayRail();
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card rail53-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="rail53-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('jake'));
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, extended: true, title: '铁轨吸金磁铁与涂鸦滑板', shell, catalogCard,
    styles: [...base.styles, 'foundation/layout.css', 'foundation/station.css', 'foundation/home-subway.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const note = document.getElementById('t2-scene-desc');
      if (note) note.textContent = scenes[key];
    },
    postedNotice(text) {
      const message = document.createDocumentFragment();
      message.append(sticker('receipt'), document.createTextNode(text));
      return message;
    },
  });
}
