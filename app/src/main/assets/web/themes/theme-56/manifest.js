'use strict';

{
  const id = 'theme-56', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const objects = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = key => root + 'assets/home-wonka/' + key + '.webp';
  const nav = {home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings'};
  const profile = {
    'profile-theme': 'hero', 'profile-assets-entry': 'purse', 'profile-recognition-entry': 'camera',
    'profile-memory-lane': 'bill', 'profile-invite-entry': 'gift', backup: 'budget',
    'profile-app-lock': 'key', 'profile-privacy': 'credit', 'profile-feedback': 'letter', 'profile-about': 'factory'
  };
  const scenes = {home: '金券钱袋与待办', ledger: '收支账簿', picker: '账单月份选择',
    manual: '白巧克力夹心键盘', plans: '心愿与缴费计划', settings: '我的账本与装扮'};

  function piece(key) {
    const img = document.createElement('img');
    img.src = objects(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homePiece(key, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = homeArt(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncWonkaRail(rail) {
    if (!rail) return;
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    chip.classList.add('is-golden-ticket');
    chip.dataset.railQuery = '甜品';
    const label = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
    if (label && label.textContent !== '抽中纯金奖券') label.textContent = '抽中纯金奖券';
  }

  function observeLiveWonkaRail() {
    const bind = () => {
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._wk56RailObserver) return;
      syncWonkaRail(rail);
      const obs = new MutationObserver(() => syncWonkaRail(rail));
      obs.observe(rail, {childList: true, subtree: true});
      rail._wk56RailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, {once: true});
    } else {
      queueMicrotask(bind);
    }
  }

  class WonkaTicketPurse extends HTMLElement {
    connectedCallback() {
      this.observer = new MutationObserver(() => this.syncTicketRuler());
      this.observer.observe(this, {childList: true});
      this.syncTicketRuler();
      observeLiveWonkaRail();
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
    syncTicketRuler() {
      const lane = this.querySelector('.hub-ruler-wrap');
      if (!lane) return;
      const tag = lane.querySelector('.hub-pin-tag');
      if (tag && !tag.querySelector('b')) {
        const match = tag.textContent.trim().match(/^(\S+)\s+(\d+%)$/);
        if (match) {
          tag.innerHTML = '<em>' + match[1] + '</em><b>' + match[2] + '</b>';
        }
      }
    }
  }
  if (!customElements.get('wonka-ticket-purse')) {
    customElements.define('wonka-ticket-purse', WonkaTicketPurse);
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const el = template.content;
    const home = el.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'wk56-candy-header';
      header.setAttribute('aria-hidden', 'true');
      const waterfall = homePiece('candy-waterfall', 'wk56-candy-waterfall');
      waterfall.width = 1440;
      waterfall.height = 432;
      waterfall.decoding = 'async';
      waterfall.fetchPriority = 'high';
      header.append(waterfall);
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年甜品巧克力多少」';

      syncWonkaRail(home.querySelector('#hub-quick-rail'));

      const motto = document.createElement('div');
      motto.className = 'wk56-ticket-motto';
      motto.setAttribute('aria-hidden', 'true');
      const wish = document.createElement('strong');
      wish.textContent = '年末奇幻糖果礼盒心愿';
      const line = document.createElement('span');
      line.textContent = ' · 每一笔甜蜜开销清晰在册';
      motto.append(wish, line);
      home.querySelector('#hub-feed').before(motto);
    }

    el.querySelectorAll('#home .hub-service').forEach(button => {
      button.querySelector('.hub-icon').firstElementChild.replaceWith(homePiece(button.dataset.service));
    });

    const budgetHost = el.getElementById('hub-month-budget');
    if (budgetHost) {
      const purse = document.createElement('wonka-ticket-purse');
      purse.id = budgetHost.id;
      purse.className = budgetHost.className;
      purse.dataset.steadyLabel = '甜蜜与节奏极稳';
      budgetHost.replaceWith(purse);
    }

    for (const button of el.querySelectorAll('#primary-navigation .nav-item')) {
      // The real SVG remains FluidMotion's origin for opening and closing the entry form.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : nav[button.dataset.tab]));
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      if (button.dataset.tab === 'home') {
        svg.setAttribute('preserveAspectRatio', 'none');
        image.setAttribute('preserveAspectRatio', 'none');
      }
      svg.replaceChildren(image);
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

    for (const [entry, art] of Object.entries(profile)) {
      const icon = el.querySelector('#' + entry + ' > .profile-icon');
      if (icon) { icon.classList.add('wk56-profile-art'); icon.replaceChildren(piece(art)); }
    }

    observeLiveWonkaRail();
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card wk56-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="wk56-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(piece('hero'));
    return card;
  }

  LedgerThemes.register({...layout, id, root, title: '旺卡纯金奖券', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/confectionery.css', 'foundation/home-wonka.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) { const desc = document.getElementById('t2-scene-desc'); if (desc) desc.textContent = scenes[key]; },
    postedNotice(text) {
      const fragment = document.createDocumentFragment(), seal = piece('reimburse');
      seal.className = 'wk56-posted-seal';
      fragment.append(seal, document.createTextNode(text));
      return fragment;
    }
  });
}
