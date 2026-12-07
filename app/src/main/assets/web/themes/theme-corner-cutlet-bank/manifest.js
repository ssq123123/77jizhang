'use strict';

{
  const id = 'theme-corner-cutlet-bank';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const hdArt = name => root + 'assets/home-hd/' + name + '.webp';
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings',
  };
  const scenes = {
    home: '墙角钱袋', ledger: '棉布明细簿', manual: '布章分类与记账键盘',
    plans: '储蓄罐与计划日历', settings: '墙角工具袋', picker: '布扣月历'
  };
  const chapters = {
    journal: 'ledger ledger-books bill-search stats expense-category trend monthly-review annual-bill',
    calendar: 'plans payment-plans payment-editor cashflow-calendar installments credit-cycles',
    savings: 'assets account-add asset-checkup asset-review-editor budget-center goal-editor goal-detail wish-archive wish-savings',
    errands: 'reimbursements shared-aa social-ledger gear-studio cooling-pool active-hub pending-hub milestones',
    pencil: 'manual import global-search screenshot-review smart-entry help-feedback support-ticket-detail',
    pocket: 'settings account-profile themes theme-preview vip-benefits vip-plans invite-hub memory-gallery',
    seal: 'privacy-lock data-privacy backup-center recognition-settings about-app about-updates about-licenses-page'
  };

  function image(src) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = src;
    return img;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const labelSpan = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (labelSpan && labelSpan.textContent !== '1%瘦肉99%省钱决心') {
      labelSpan.textContent = '1%瘦肉99%省钱决心';
    }
    if (third.dataset.railQuery !== '餐饮') {
      third.dataset.railQuery = '餐饮';
    }
    if (third.hasAttribute('data-service')) {
      third.removeAttribute('data-service');
    }
  }

  function suppressDevSseDisconnectToast() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    const bar = document.getElementById('ledger-dev-error');
    if (bar && bar.textContent && bar.textContent.includes('页面连接中断')) {
      bar.hidden = true;
    }
  }

  let railObserver = null;
  let devErrorObserver = null;
  function attachRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    suppressDevSseDisconnectToast();
    if (document.body && !devErrorObserver) {
      devErrorObserver = new MutationObserver(() => {
        if (LedgerThemes.current() === id) {
          suppressDevSseDisconnectToast();
        }
      });
      devErrorObserver.observe(document.body, { childList: true, subtree: true });
    }
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    patchQuickRail(rail);
    if (railObserver) railObserver.disconnect();
    railObserver = new MutationObserver(() => {
      if (LedgerThemes.current() === id) {
        patchQuickRail(rail);
      }
    });
    railObserver.observe(rail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    for (const [chapter, ids] of Object.entries(chapters)) {
      for (const page of dom.querySelectorAll(ids.split(' ').map(key => '#' + key).join(','))) page.dataset.cutletChapter = chapter;
    }
    const corner = document.createElement('div');
    corner.className = 'cutlet-wall';
    corner.setAttribute('aria-hidden', 'true');
    dom.querySelector('#home .hub-search-zone').before(corner);

    const omniCopy = dom.querySelector('#home .hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「躲在墙角悄悄攒了多少」';

    const monthBudget = dom.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '缩在角落·稳稳攒钱';

    patchQuickRail(dom.querySelector('#hub-quick-rail'));

    for (const entry of dom.querySelectorAll('#home .hub-service')) {
      // The reimbursement count lives next to the picture, not inside it.
      entry.querySelector('.hub-icon').firstElementChild.replaceWith(image(hdArt(entry.dataset.service)));
    }
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const iconKey = isManual ? 'nav-manual' : navIcons[button.dataset.tab];
      if (!iconKey) continue;
      const stamp = document.createElementNS(svg.namespaceURI, 'image');
      stamp.setAttribute('href', hdArt(iconKey));
      stamp.setAttribute('width', '100');
      stamp.setAttribute('height', '100');
      svg.setAttribute('viewBox', '0 0 100 100');
      svg.replaceChildren(stamp); // FluidMotion measures this original SVG.
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!svg.nextElementSibling) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    queueMicrotask(attachRailObserver);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', attachRailObserver, { once: true });
    }
    const pockets = {
      'profile-assets-entry': 'objects/cutlet-bank.webp', 'profile-recognition-entry': 'objects/microphone.webp',
      'profile-invite-entry': 'objects/aa.webp', 'profile-memory-lane': 'category-icons/photography.png',
      backup: 'objects/books.webp', 'profile-theme': 'objects/pinned-swatch.webp',
      'profile-app-lock': 'category-icons/rent.png', 'profile-privacy': 'category-icons/insurance.png',
      'profile-feedback': 'category-icons/social.png', 'profile-about': 'objects/bear.webp'
    };
    for (const [entry, file] of Object.entries(pockets)) {
      const slot = dom.querySelector('#' + entry + ' > .profile-icon');
      const img = image(assets + file);
      img.className = 'profile-icon cutlet-menu-icon';
      slot.replaceWith(img);
    }
    dom.querySelector('.manual-hero-swap-chip').textContent = '换布章 ›';
    dom.querySelector('.manual-hero-sub').firstChild.nodeValue = '本笔布章：';
    dom.querySelector('#t2-sticker-title').textContent = '分类布章';
    dom.querySelector('#t2-rp-change').textContent = '换布章 ›';
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card cutlet-catalog-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div><strong data-theme-title></strong><span class="cutlet-catalog-status"><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(image(art('cutlet-bank')));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '墙角省钱团与炸猪排零钱罐', extended: true,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/cotton.css', 'pages.css', 'sheets.css', 'home.css', 'home-hd.css'],
    shell, catalogCard,
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[scene];
      const caption = document.getElementById('t2-dock-sub');
      if (caption) caption.textContent = '水溶彩铅 · 棉布缝线';
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment();
      const mark = image(art('reimburse'));
      mark.className = 'cutlet-posted';
      notice.append(mark, document.createTextNode(text));
      return notice;
    }
  });
}
