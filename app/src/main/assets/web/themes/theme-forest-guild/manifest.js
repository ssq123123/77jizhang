'use strict';

{
  const id = 'theme-forest-guild';
  const pack = 'themes/' + id + '/';
  const base = 'theme-2';
  const layout = LedgerThemes.layout(base);
  const art = name => pack + 'assets/' + name + '.webp';
  const hdArt = name => pack + 'assets/home-hd/' + name + '.webp';
  const navigation = {home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings'};
  const navLabels = {home: '首页', ledger: '明细', plans: '计划', settings: '我的'};
  const chapters = {
    journal: 'ledger ledger-books expense-category active-hub pending-hub reimbursements social-ledger installments shared-aa credit-cycles',
    survey: 'trend stats monthly-review annual-bill cashflow-calendar',
    ink: 'manual smart-entry screenshot-review',
    garden: 'plans goal-editor payment-editor goal-detail wish-archive payment-plans wish-savings milestones cooling-pool gear-studio',
    treasury: 'assets account-add asset-review-editor asset-checkup budget-center',
    archive: 'import backup-center memory-gallery',
    compass: 'global-search bill-search help-feedback support-ticket-detail',
    lodge: 'settings account-profile recognition-settings invite-hub about-app about-updates about-licenses-page themes theme-preview',
    seal: 'privacy-lock data-privacy vip-benefits vip-plans',
  };
  const tools = {
    'profile-recognition-entry': 'search-lens', 'profile-invite-entry': 'guild-token',
    'profile-assets-entry': 'vault', 'profile-memory-lane': 'forest-map', backup: 'archive',
    'profile-theme': 'ink-stone', 'profile-app-lock': 'privacy-lock', 'profile-privacy': 'privacy-lock',
    'profile-feedback': 'messenger', 'profile-about': 'wuxian'
  };
  const scenes = {
    home: '会馆委托与月度钱袋', ledger: '会馆收支任务簿', manual: '墨团砚台与记账键盘',
    plans: '林间心愿与缴费日程', settings: '会馆身份与装扮', picker: '任务簿月份索引'
  };

  function figure(name) {
    const image = document.createElement('img');
    image.src = art(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function hdFigure(name) {
    const image = document.createElement('img');
    image.src = hdArt(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function isForestGuildActive() {
    if (typeof LedgerThemes?.current === 'function') {
      return LedgerThemes.current() === id;
    }
    return document.documentElement.dataset.ledgerTheme === id;
  }

  const quickRailCopy = [
    ['灵动胶囊自动记', null],
    ['微信账单导入', null],
    ['空间系 · 一秒收纳账单', '今年外卖烤肉花多少'],
  ];

  function syncGuildQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    quickRailCopy.forEach(([label, query], idx) => {
      const chip = chips[idx];
      if (!chip) return;
      const span = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('.hub-rail-face span');
      if (span && span.textContent !== label) {
        span.textContent = label;
      }
      if (query && chip.getAttribute('data-rail-query') !== query) {
        chip.setAttribute('data-rail-query', query);
      }
    });
  }

  function suppressDevSseDisconnectToast() {
    if (!isForestGuildActive()) return;
    const bar = document.getElementById('ledger-dev-error');
    if (bar && bar.textContent && bar.textContent.includes('页面连接中断')) {
      bar.hidden = true;
    }
  }

  function bindGuildQuickRailObserver() {
    if (!isForestGuildActive()) return;
    suppressDevSseDisconnectToast();
    if (document.body && document.body.dataset.fgHdDevGuard !== '1') {
      document.body.dataset.fgHdDevGuard = '1';
      new MutationObserver(() => {
        if (isForestGuildActive()) {
          suppressDevSseDisconnectToast();
        }
      }).observe(document.body, { childList: true });
    }
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    syncGuildQuickRail(liveRail);
    if (liveRail.dataset.fgHdObserved === '1') return;
    liveRail.dataset.fgHdObserved = '1';
    new MutationObserver(() => {
      if (isForestGuildActive()) {
        syncGuildQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    for (const [chapter, pagesInChapter] of Object.entries(chapters)) {
      for (const pageId of pagesInChapter.split(' ')) dom.getElementById(pageId).dataset.fgChapter = chapter;
    }
    const home = dom.querySelector('#home');
    if (home) {
      const hdHeader = document.createElement('div');
      hdHeader.className = 'fg-hd-header';
      hdHeader.setAttribute('aria-hidden', 'true');
      home.prepend(hdHeader);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年外卖烤肉花多少」';

      syncGuildQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) monthBudget.dataset.steadyLabel = '灵域充盈 · 心平气和';
    }
    for (const tile of dom.querySelectorAll('#home .hub-service')) {
      // The reimbursement counter is the icon's sibling, not part of the drawing.
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(hdFigure(tile.dataset.service));
    }
    const credit = dom.querySelector('.hub-services [data-service="credit"]');
    credit.title = '会馆挂账';
    credit.setAttribute('aria-label', '信用卡账期，会馆挂账');
    for (const [key, name] of Object.entries(tools)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('fg-menu-art'); icon.replaceChildren(figure('objects/' + name)); }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // The sheet transition measures this SVG. Change its paint, not its origin or action.
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', hdArt(isManual ? 'nav-manual' : navigation[button.dataset.tab]));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (navLabels[button.dataset.tab]) {
        const text = navLabels[button.dataset.tab];
        button.setAttribute('aria-label', text);
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = text;
      }
    }

    queueMicrotask(bindGuildQuickRailObserver);
    setTimeout(bindGuildQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindGuildQuickRailObserver, { once: true });
    }
    return template.innerHTML;
  }

  function postedNotice(text) {
    const notice = document.createDocumentFragment();
    const seal = figure('objects/receipt-seal');
    seal.className = 'fg-posted-seal';
    notice.append(seal, document.createTextNode(text));
    return notice;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card forest-guild-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="forest-guild-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('purse-guardian'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title: '罗小黑战记', extended: true, shell, catalogCard, postedNotice,
    root: pack,
    styles: [...layout.styles, 'foundation/inherited.css', 'foundation/guild.css', 'home.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, pack + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    }
  });
}
