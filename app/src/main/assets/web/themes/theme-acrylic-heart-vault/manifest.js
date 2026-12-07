'use strict';

{
  const id = 'theme-acrylic-heart-vault';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/' + key + '.webp';
  const homeArt = key => root + 'assets/home-y2k/' + key + '.webp';
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };
  const scenes = {
    home: '首页 · 三色文具台', ledger: '明细 · 透明卡套', manual: '记一笔 · 分类吊牌与亚克力键帽',
    plans: '计划 · 心愿储蓄卡', settings: '我的 · 个人文具盒', picker: '月份 · 透明月历索引'
  };
  const rooms = {
    books: 'ledger ledger-books wish-archive', budget: 'account-add backup-center', reimburse: 'reimbursements screenshot-review',
    calendar: 'cashflow-calendar payment-editor', installment: 'installments', subscriptions: 'payment-plans recognition-settings',
    wishes: 'plans goal-editor goal-detail wish-savings', iou: 'social-ledger', aa: 'shared-aa', credit: 'credit-cycles',
    gear: 'gear-studio memory-gallery', cooling: 'cooling-pool', stats: 'stats trend expense-category asset-checkup asset-review-editor monthly-review annual-bill',
    'objects/widget-mark': 'assets budget-center milestones vip-plans vip-benefits', 'objects/diary': 'manual import smart-entry active-hub pending-hub',
    'objects/lock': 'privacy-lock data-privacy', 'objects/lens': 'global-search bill-search', 'objects/bell': 'help-feedback support-ticket-detail',
    'objects/hearts': 'settings account-profile themes theme-preview invite-hub about-app about-licenses-page about-updates'
  };
  const profile = {
    'profile-assets-entry': 'objects/widget-mark', 'profile-recognition-entry': 'objects/lens', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'gear', backup: 'budget', 'profile-theme': 'objects/palette', 'profile-app-lock': 'objects/lock',
    'profile-privacy': 'objects/shield', 'profile-feedback': 'objects/bell', 'profile-about': 'books'
  };

  function img(key) {
    const node = document.createElement('img');
    node.alt = '';
    node.draggable = false;
    node.src = art(key);
    return node;
  }

  function homeImg(key, cls = '') {
    const node = document.createElement('img');
    if (cls) node.className = cls;
    node.alt = '';
    node.draggable = false;
    node.src = homeArt(key);
    return node;
  }

  function syncY2kQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const labels = ['灵动胶囊自动记', '微信账单导入', '千禧甜酷攒钱'];
    chips.forEach((chip, idx) => {
      if (!labels[idx]) return;
      if (idx === 2) chip.dataset.railQuery = '谷子文具';
      const span = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span:last-child');
      if (span && span.textContent !== labels[idx]) span.textContent = labels[idx];
    });
  }

  function observeLiveY2kRail() {
    const bind = () => {
      if (LedgerThemes.current() !== id) return;
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._ahvY2kObserver) return;
      syncY2kQuickRail(rail);
      const obs = new MutationObserver(() => {
        if (LedgerThemes.current() !== id) return;
        syncY2kQuickRail(rail);
      });
      obs.observe(rail, { childList: true, subtree: true });
      rail._ahvY2kObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const dom = tpl.content;
    for (const [key, ids] of Object.entries(rooms)) {
      for (const screen of dom.querySelectorAll(ids.split(' ').map(value => '#' + value).join(','))) {
        screen.classList.add('ahv-room');
        screen.style.setProperty('--ahv-room-art', 'url("' + new URL(art(key), document.baseURI).href + '")');
      }
    }

    const home = dom.querySelector('#home');
    if (home) {
      const rails = document.createElement('div');
      rails.className = 'ahv-binder-rails';
      rails.setAttribute('aria-hidden', 'true');
      for (const top of [76, 182, 291, 810, 912, 1014, 1118]) {
        const ring = homeImg('chrome-binder-ring', 'ahv-binder-ring');
        ring.style.setProperty('--ring-top', top);
        rails.append(ring);
      }
      for (const [left, top, size] of [[29, 17, 39], [47, 144, 27], [699, 371, 40]]) {
        const sparkle = homeImg('silver-sparkle', 'ahv-page-sparkle');
        sparkle.style.setProperty('--spark-left', left);
        sparkle.style.setProperty('--spark-top', top);
        sparkle.style.setProperty('--spark-size', size);
        rails.append(sparkle);
      }
      home.prepend(rails);
      const pocket = home.querySelector('.hub-services');
      const hardware = document.createElement('span');
      hardware.className = 'ahv-pocket-hardware';
      hardware.setAttribute('aria-hidden', 'true');
      for (const top of [17, 79, 140, 202, 264]) {
        const stud = homeImg('rhinestone-stud', 'ahv-pocket-stud');
        stud.style.setProperty('--stud-top', top);
        hardware.append(stud);
      }
      pocket.append(hardware);
      const searchZone = home.querySelector('.hub-search-zone');
      if (searchZone) {
        const charm = homeImg('flip-phone-charm', 'ahv-flip-phone-charm');
        charm.setAttribute('aria-hidden', 'true');
        searchZone.append(charm);
      }
      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年谷子文具花多少」';
      }
      syncY2kQuickRail(home.querySelector('#hub-quick-rail'));
      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '甜酷自律·极稳';
      }
    }

    for (const control of dom.querySelectorAll('#home .hub-service')) {
      // Only change the illustration; the counter belongs to the reimbursement controller.
      control.querySelector('.hub-icon').firstElementChild.replaceWith(homeImg(control.dataset.service));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const face = document.createElementNS(svg.namespaceURI, 'image');
      if (button.id === 'manual-add') {
        face.setAttribute('href', homeArt('nav-manual'));
        face.setAttribute('width', '502');
        face.setAttribute('height', '268');
        svg.setAttribute('viewBox', '0 0 502 268');
        svg.replaceChildren(face);
        button.setAttribute('aria-label', '记一笔');
        let span = button.querySelector('.nav-face > span');
        if (!span) {
          span = document.createElement('span');
          svg.after(span);
        }
        span.textContent = '记一笔';
      } else {
        face.setAttribute('href', homeArt(navIcons[button.dataset.tab]));
        face.setAttribute('width', '192');
        face.setAttribute('height', '192');
        svg.setAttribute('viewBox', '0 0 192 192');
        svg.replaceChildren(face);
        if (button.dataset.tab === 'ledger') {
          button.setAttribute('aria-label', '明细');
          if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
        }
      }
    }

    for (const [key, piece] of Object.entries(profile)) {
      const target = dom.querySelector('#' + key + ' > .profile-icon');
      target.classList.add('ahv-profile-tool');
      target.replaceChildren(img(piece));
    }
    const vibration = dom.querySelector('.profile-haptics-row > .profile-icon');
    vibration.classList.add('ahv-profile-tool');
    vibration.replaceChildren(img('objects/phone'));
    dom.querySelector('#t2-sticker-title').textContent = '分类吊牌册';
    dom.querySelector('#t2-sticker-shelf').setAttribute('aria-label', '精选分类吊牌');
    dom.querySelector('#t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件装扮');
    observeLiveY2kRail();
    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card ahv-catalog-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="ahv-catalog-copy"><i aria-hidden="true"></i><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    const vault = img('objects/widget-mark');
    vault.loading = 'lazy';
    card.append(vault);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '千禧甜酷文具 · 三色亚克力爱心金库', shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'acrylic.css', 'surfaces.css', 'home.css', 'home-y2k.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
      const subtitle = document.getElementById('t2-dock-sub');
      if (subtitle) subtitle.textContent = '账本、分类与记录保持不变';
      const customize = document.getElementById('t2-preview-customize');
      if (customize && LedgerThemes.current() === id) customize.textContent = '选分类吊牌 ›';
    },
    postedNotice(text) {
      const sign = img('reimburse');
      sign.className = 'ahv-posted';
      const receipt = document.createDocumentFragment();
      receipt.append(sign, document.createTextNode(text));
      return receipt;
    }
  });
}
