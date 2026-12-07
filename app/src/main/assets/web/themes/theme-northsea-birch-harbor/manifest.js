'use strict';

{
  const id = 'theme-northsea-birch-harbor';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const homeArt = name => root + 'assets/home-fjord/' + name + '.webp';
  const scenes = {
    home: '白桦码头与月度钱袋', ledger: '航海账簿', manual: '白桦记账台',
    plans: '港口日历与心愿', settings: '我的藏宝港', picker: '账簿月份'
  };
  const fittings = {
    'profile-assets-entry': 'purse', 'profile-recognition-entry': 'compass',
    'profile-invite-entry': 'bottle', 'profile-memory-lane': 'camera', backup: 'chart',
    'profile-theme': 'widget-mark', 'profile-app-lock': 'privacy-lock',
    'profile-privacy': 'privacy-lock', 'profile-feedback': 'widget-voice', 'profile-about': 'boathouse'
  };
  const navIcons = {
    home: ['nav-home', 768, 465],
    ledger: ['nav-ledger', 411, 323],
    manual: ['nav-add', 768, 594],
    plans: ['nav-plans', 343, 342],
    settings: ['nav-settings', 402, 374]
  };

  function picture(path, className) {
    const img = document.createElement('img');
    img.src = root + 'assets/' + path + '.webp';
    img.alt = '';
    img.draggable = false;
    if (className) img.className = className;
    return img;
  }

  function fjordPicture(name, className) {
    const img = document.createElement('img');
    img.src = homeArt(name);
    img.alt = '';
    img.draggable = false;
    if (className) img.className = className;
    return img;
  }

  function syncBirchRail(rail) {
    // The first chip can become a live reimbursement/review action; only the third is thematic.
    const voyage = rail.querySelector('.hub-rail-chip:last-child');
    voyage.dataset.railQuery = '远航';
    voyage.querySelector('.hub-rail-face > span').textContent = '顺风满帆·稳泊藏宝湾';
  }

  class BirchHarborPurse extends HTMLElement {
    connectedCallback() {
      const rail = this.closest('#home').querySelector('#hub-quick-rail');
      this.railObserver = new MutationObserver(() => syncBirchRail(rail));
      this.railObserver.observe(rail, {childList: true});
      this.observer = new MutationObserver(() => this.dressStage());
      this.observer.observe(this, {childList: true});
      this.dressStage();
    }
    disconnectedCallback() {
      this.observer.disconnect();
      this.railObserver.disconnect();
    }
    dressStage() {
      const art = this.querySelector('.hub-clay-art, .hub-unconf-art');
      if (art) art.src = homeArt('cockpit-hero');
      const amount = this.querySelector('.hub-story-row > span:first-child b');
      if (amount && /^¥[\d,]+$/.test(amount.textContent)) amount.append('.00');
    }
  }
  if (!customElements.get('birch-harbor-purse')) {
    customElements.define('birch-harbor-purse', BirchHarborPurse);
  }

  function shell(pages, assets) {
    const fragment = document.createElement('template');
    fragment.innerHTML = layout.shell(pages, assets);
    const dom = fragment.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = fjordPicture('scene-header', 'nb-fjord-header');
      header.alt = '北海白桦藏宝港·峡湾风帆航海志';
      // The other tabs mount with home, before the late theme CSS necessarily arrives.
      // Keep their original paper URL independent of the consuming sheet's directory.
      const paper = document.createElement('style');
      const grainURL = new URL(root + 'assets/birch-grain.svg', document.baseURI);
      paper.textContent = ':root[data-ledger-theme="' + id + '"]{--nb-grain:url("' + grainURL.href + '")}';
      home.prepend(paper, header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「本季远航物资储备多少」';

      syncBirchRail(home.querySelector('#hub-quick-rail'));

      const motto = document.createElement('p');
      motto.className = 'nb-motto';
      motto.textContent = '北国极光之旅远航储蓄心愿 · 顺着洋流稳稳攒满藏宝海湾';
      const feed = home.querySelector('#hub-feed');
      feed.before(motto);
      const tools = document.createElement('div');
      tools.className = 'nb-channel-tools';
      tools.append(home.querySelector('#hub-live-pill'), home.querySelector('#hub-crown-actions'));
      feed.after(tools);

      for (const service of home.querySelectorAll('button.hub-service[data-service]')) {
        // Only replace the drawing. The reimbursement badge is a separate, live child.
        service.querySelector('.hub-icon').firstElementChild.replaceWith(fjordPicture(service.dataset.service));
      }

      const host = dom.getElementById('hub-month-budget');
      if (host) {
        const purse = document.createElement('birch-harbor-purse');
        purse.id = host.id;
        purse.className = host.className;
        purse.dataset.steadyLabel = '港湾风平·仓货满载';
        host.replaceWith(purse);
      }
    }

    for (const [entry, name] of Object.entries(fittings)) {
      const well = dom.getElementById(entry).querySelector('.profile-icon');
      well.classList.add('nb-fitting');
      well.replaceChildren(picture('objects/' + name));
    }
    const haptics = dom.querySelector('.profile-haptics-row .profile-icon');
    haptics.classList.add('nb-fitting');
    haptics.replaceChildren(picture('objects/knot'));

    // Update all 5 bottom navigation items while keeping live <svg> for the motion controller.
    const tabLabels = {home: '首页', ledger: '明细', plans: '计划', settings: '我的'};
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      const [name, width, height] = navIcons[isManual ? 'manual' : button.dataset.tab];
      svg.setAttribute('viewBox', '0 0 ' + width + ' ' + height);
      svg.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      sprite.setAttribute('width', width);
      sprite.setAttribute('height', height);
      sprite.setAttribute('href', homeArt(name));
      svg.replaceChildren(sprite);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        let label = svg.nextElementSibling;
        if (!label) {
          label = document.createElement('span');
          svg.after(label);
        }
        label.textContent = '记一笔';
      } else {
        const txt = tabLabels[button.dataset.tab];
        if (txt) {
          button.setAttribute('aria-label', txt);
          if (svg.nextElementSibling) svg.nextElementSibling.textContent = txt;
        }
      }
    }

    return fragment.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card nb-harbor-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="nb-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(picture('objects/widget-mark'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, shell, extended: true, title: '北海白桦藏宝港', catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/birch.css', 'home.css', 'harbor-rooms.css', 'home-fjord.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      fragment.append(picture('objects/receipt', 'nb-receipt'), document.createTextNode(text));
      return fragment;
    }
  });
}
