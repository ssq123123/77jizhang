'use strict';

{
  const id = 'theme-wheat-merchant';
  const root = 'themes/' + id + '/';
  const shared = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-wheat/' + name;
  const RAIL_THIRD_LABEL = '贤狼精算 · 稳赚特雷尼银币';
  const RAIL_THIRD_QUERY = '这趟买红苹果花了多少银币';
  const scenes = {
    home: '麦田集市与钱袋中枢', ledger: '行商收支账簿', manual: '商桌记一笔与金额键盘',
    plans: '行程中的心愿与缴费', settings: '行商手记与装扮', picker: '选择账单月份'
  };
  const chapters = {
    journal: 'ledger expense-category ledger-books shared-aa social-ledger reimbursements installments bill-search',
    road: 'plans payment-editor goal-editor goal-detail wish-archive wish-savings payment-plans cashflow-calendar gear-studio cooling-pool',
    scale: 'stats trend monthly-review annual-bill budget-center assets account-add asset-checkup asset-review-editor credit-cycles',
    stall: 'settings account-profile vip-benefits vip-plans themes theme-preview invite-hub milestones memory-gallery',
    lamplight: 'manual import smart-entry screenshot-review recognition-settings global-search active-hub pending-hub',
    strongbox: 'backup-center data-privacy privacy-lock about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };
  const tools = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'reimburse', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'calendar', backup: 'books', 'profile-theme': 'holo', 'profile-app-lock': 'privacy-lock',
    'profile-privacy': 'privacy-lock', 'profile-feedback': 'widget-voice', 'profile-about': 'inn'
  };
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp'
  };
  const navLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的'
  };

  function illustration(name) {
    const img = document.createElement('img');
    img.src = object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeIllustration(name) {
    const img = document.createElement('img');
    img.src = homeArt(name + '.webp');
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    if (labelSpan && labelSpan.textContent !== RAIL_THIRD_LABEL) {
      labelSpan.textContent = RAIL_THIRD_LABEL;
    }
    if (third.hasAttribute('data-rail-query') && third.getAttribute('data-rail-query') !== RAIL_THIRD_QUERY) {
      third.setAttribute('data-rail-query', RAIL_THIRD_QUERY);
    }
  }

  function mountQuickRailObserver() {
    if (window.LedgerThemes?.current?.() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.wmRailObserved === '1') return;
    rail.dataset.wmRailObserved = '1';
    syncQuickRail(rail);
    new MutationObserver(() => {
      if (window.LedgerThemes?.current?.() !== id) return;
      syncQuickRail(rail);
    }).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = shared.shell(pages, assets);
    const dom = frame.content;
    for (const [chapter, ids] of Object.entries(chapters)) {
      for (const name of ids.split(' ')) dom.getElementById(name).dataset.wheatChapter = chapter;
    }

    const home = dom.getElementById('home');
    if (home) {
      const header = document.createElement('div');
      header.className = 'wm-wagon-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「这趟买红苹果花了多少银币」';
      }

      syncQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '行商老练 · 利市三倍';
      }

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        // The reimbursement count (#hub-reimburse-count) is a separate sibling node owned by the controller.
        const first = tile.querySelector('.hub-icon > :first-child');
        if (first) first.replaceWith(homeIllustration(tile.dataset.service));
      }
    }

    for (const tab of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // The native sheet transition measures this exact SVG; replace its graphic, not the target.
      const svg = tab.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = tab.id === 'manual-add';
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[tab.dataset.tab]));
      image.setAttribute('width', '80');
      image.setAttribute('height', '80');
      svg.setAttribute('viewBox', '0 0 80 80');
      svg.replaceChildren(image);

      if (isManual) {
        tab.setAttribute('aria-label', '记一笔');
        if (!tab.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else {
        const text = navLabels[tab.dataset.tab];
        if (text) {
          tab.setAttribute('aria-label', text);
          const span = tab.querySelector('.nav-face > span');
          if (span) span.textContent = text;
        }
      }
    }

    for (const [key, name] of Object.entries(tools)) {
      const slot = dom.getElementById(key).querySelector('.profile-icon');
      const icon = illustration(name);
      icon.className = 'profile-icon wm-profile-art';
      slot.replaceWith(icon);
    }

    queueMicrotask(mountQuickRailObserver);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', mountQuickRailObserver, { once: true });
    }

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card wm-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="wm-card-copy"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(illustration('widget-mark'));
    return card;
  }

  LedgerThemes.register({
    ...shared, id, root, title: '行商麦穗账簿', extended: true, shell, catalogCard,
    styles: [...shared.styles, 'layout.css', 'paper.css', 'departments.css', 'market.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(name => [name, root + 'previews/' + name + '.webp'])),
    previewScene(name) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[name];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const stamp = illustration('reimburse');
      stamp.className = 'wm-posted-stamp';
      fragment.append(stamp, document.createTextNode(text));
      return fragment;
    }
  });
}
