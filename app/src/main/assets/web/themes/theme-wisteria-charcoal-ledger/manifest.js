'use strict';

{
  const id = 'theme-wisteria-charcoal-ledger';
  const root = 'themes/' + id + '/';
  const shared = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/' + name + '.webp';
  const scenes = {
    home: '紫藤便当窗景 · 炭火钱袋', ledger: '市松布封 · 收支账簿', manual: '火纹落印 · 算式键盘',
    plans: '牛锅便当 · 心愿与缴费', settings: '藤花家纹 · 我的装扮', picker: '折页花笺 · 账簿月份'
  };
  // These are surface materials, not routes. Controllers still own every navigation and field.
  const leaves = {
    ichimatsu: {
      books: 'ledger ledger-books expense-category import backup-center about-app about-updates about-licenses-page',
      purse: 'assets account-add asset-checkup asset-review-editor budget-center',
      stats: 'trend stats monthly-review annual-bill'
    },
    asanoha: {
      aa: 'shared-aa settings account-profile themes theme-preview invite-hub',
      reimburse: 'reimbursements screenshot-review recognition-settings smart-entry global-search bill-search help-feedback support-ticket-detail',
      credit: 'credit-cycles privacy-lock data-privacy vip-benefits vip-plans'
    },
    uroko: {
      gift: 'social-ledger milestones memory-gallery', installment: 'installments', gear: 'gear-studio',
      calendar: 'payment-editor payment-plans cashflow-calendar', cooling: 'cooling-pool'
    },
    kaen: {
      wishes: 'plans goal-editor goal-detail wish-archive wish-savings', 'flame-guard': 'manual',
      'todo-shop': 'active-hub pending-hub'
    }
  };
  const profile = {
    'profile-assets-entry': 'purse', 'profile-recognition-entry': 'smart-capsule-clay', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'calendar', backup: 'installment', 'profile-theme': 'aa', 'profile-app-lock': 'objects/privacy-lock',
    'profile-privacy': 'privacy-shield', 'profile-feedback': 'help-feedback-clay', 'profile-about': 'books'
  };
  const navArt = {
    home: ['nav-house', 73, 54], ledger: ['nav-scroll', 58, 54],
    manual: ['nav-seal', 94, 59], plans: ['nav-calendar', 46, 54], settings: ['nav-mask', 59, 54]
  };

  function image(name) {
    const node = document.createElement('img');
    node.src = art(name);
    node.alt = '';
    node.draggable = false;
    return node;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = shared.shell(pages, assets);
    const dom = frame.content;
    const home = dom.getElementById('home');
    const scene = image('window-home/window');
    scene.className = 'wcl-window-scene';
    scene.width = 1080;
    scene.height = 354;
    scene.setAttribute('fetchpriority', 'high');
    home.prepend(scene);
    home.querySelector('.hub-omni-copy').textContent = '搜账单 · 查功能 · 问「今年牛锅便当多少」';
    for (const [fabric, sections] of Object.entries(leaves)) {
      for (const [crest, ids] of Object.entries(sections)) {
        for (const page of ids.split(' ')) {
          const surface = dom.getElementById(page);
          surface.dataset.wclFabric = fabric;
          surface.style.setProperty('--wcl-emblem', 'url("' + new URL(art(crest), document.baseURI).href + '")');
        }
      }
    }
    for (const item of home.querySelectorAll('.hub-service')) {
      // #hub-reimburse-count remains a live sibling: the illustration has no baked badge.
      item.querySelector('.hub-icon').firstElementChild.replaceWith(image('window-home/' + item.dataset.service));
    }
    for (const [key, name] of Object.entries(profile)) {
      const slot = dom.getElementById(key)?.querySelector('.profile-icon');
      if (slot) { slot.classList.add('wcl-profile-art'); slot.replaceChildren(image(name)); }
    }
    const nav = dom.getElementById('primary-navigation');
    for (const button of nav.querySelectorAll('.nav-item')) {
      const [name, width, height] = navArt[button.dataset.tab || 'manual'];
      // Record-sheet motion still measures the existing SVG element.
      const svg = button.querySelector('.nav-face > svg');
      svg.setAttribute('viewBox', `0 0 ${width} ${height}`);
      svg.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      const decoration = document.createElementNS(svg.namespaceURI, 'image');
      decoration.setAttribute('href', art('window-home/' + name));
      decoration.setAttribute('width', width);
      decoration.setAttribute('height', height);
      svg.replaceChildren(decoration);
    }
    const manualLabel = document.createElement('span');
    manualLabel.textContent = '记一笔';
    nav.querySelector('#manual-add .nav-face').append(manualLabel);
    const ledger = nav.querySelector('[data-tab="ledger"]');
    ledger.querySelector('.nav-face > span').textContent = '明细';
    ledger.setAttribute('aria-label', '明细');
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card wcl-theme-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="wcl-card-label"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    const crest = image('purse');
    crest.loading = 'lazy';
    card.append(crest);
    return card;
  }

  LedgerThemes.register({
    ...shared, id, root, extended: true, title: '炭治郎卖炭账簿与UMAI便当', shell, catalogCard,
    styles: [...shared.styles, 'layout.css', 'haori.css', 'surfaces.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const receipt = document.createDocumentFragment();
      const seal = image('binding-seal');
      seal.className = 'wcl-posted-seal';
      receipt.append(seal, document.createTextNode(text));
      return receipt;
    }
  });
}
