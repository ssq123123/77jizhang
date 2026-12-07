'use strict';

{
  const id = 'theme-woodland-honey-larder';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const asset = name => root + 'assets/' + name;
  const object = name => asset('objects/' + name + '.webp');
  const homeArt = name => asset('home-honey/' + name);
  const navIcons = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const navLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的',
  };
  const chapters = {
    journal: 'ledger ledger-books social-ledger shared-aa reimbursements installments credit-cycles bill-search',
    scale: 'stats trend expense-category monthly-review annual-bill assets account-add asset-checkup asset-review-editor',
    shelf: 'plans payment-editor payment-plans goal-editor goal-detail wish-archive wish-savings budget-center cashflow-calendar',
    desk: 'manual import screenshot-review smart-entry recognition-settings global-search gear-studio cooling-pool active-hub pending-hub',
    cabinet: 'settings account-profile themes theme-preview vip-benefits vip-plans invite-hub milestones memory-gallery',
    archive: 'privacy-lock data-privacy backup-center about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };
  const profile = {
    'profile-assets-entry': 'cabinet', 'profile-recognition-entry': 'lens',
    'profile-invite-entry': 'gift', 'profile-memory-lane': 'gear', backup: 'journal',
    'profile-theme': 'crock', 'profile-app-lock': 'privacy-lock', 'profile-privacy': 'privacy-lock',
    'profile-feedback': 'reimburse', 'profile-about': 'cottage'
  };
  const scenes = {home: '树洞储蜜室', ledger: '林间收支账簿', manual: '琥珀记账台',
    plans: '心愿储罐与缴费日历', settings: '我的储物柜', picker: '账单月份选择'};

  function painting(name) {
    const img = document.createElement('img');
    img.src = object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function honeyHomeImg(service) {
    const img = document.createElement('img');
    img.src = homeArt(service + '.webp');
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncHoneyQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    if (labelSpan && labelSpan.textContent !== '小肚腩鼓鼓 · 蜜罐也满满') {
      labelSpan.textContent = '小肚腩鼓鼓 · 蜜罐也满满';
    }
    if (third.hasAttribute('data-rail-query') && third.getAttribute('data-rail-query') !== '蜂蜜') {
      third.setAttribute('data-rail-query', '蜂蜜');
    }
  }

  function mountHoneyQuickRailObserver() {
    if (window.LedgerThemes?.current?.() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.honeyRailObserved === '1') return;
    rail.dataset.honeyRailObserved = '1';
    syncHoneyQuickRail(rail);
    new MutationObserver(() => {
      if (window.LedgerThemes?.current?.() !== id) return;
      syncHoneyQuickRail(rail);
    }).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.getElementById('home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'honey-tree-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年囤了多少罐甜蜂蜜」';
      }

      syncHoneyQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '蜜罐满溢 · 无忧无虑';
      }
    }

    for (const [chapter, ids] of Object.entries(chapters)) {
      for (const screen of dom.querySelectorAll(ids.split(' ').map(key => '#' + key).join(','))) {
        screen.dataset.honeyChapter = chapter;
      }
    }

    for (const tile of dom.querySelectorAll('#home .hub-service[data-service]')) {
      // Replace only the first child illustration, leaving live #hub-reimburse-count untouched.
      const first = tile.querySelector('.hub-icon > :first-child');
      if (first) first.replaceWith(honeyHomeImg(tile.dataset.service));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const art = document.createElementNS(svg.namespaceURI, 'image');
      art.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navIcons[button.dataset.tab]));
      art.setAttribute('width', '72');
      art.setAttribute('height', '72');
      // The transition measures this SVG; replacing its children preserves the origin and hit target.
      svg.setAttribute('viewBox', '0 0 72 72');
      svg.replaceChildren(art);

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

    for (const [key, piece] of Object.entries(profile)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      if (icon) {
        const picture = painting(piece);
        picture.className = 'profile-icon honey-menu-piece';
        icon.replaceWith(picture);
      }
    }

    for (const [preset, icon] of Object.entries({rent:'rent', utilities:'water-bill', phone:'phone', internet:'internet', subscription:'subscription'})) {
      const slot = dom.querySelector(`#plans .plan-presets button[onclick*="'${preset}'"] span`);
      if (slot) {
        const img = document.createElement('img');
        img.alt = '';
        img.src = asset('category-icons/' + icon + '.png');
        slot.replaceChildren(img);
      }
    }

    dom.getElementById('t2-sticker-title').textContent = '分类图案';
    dom.getElementById('t2-rp-change').textContent = '换图案 ›';

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', () => {
        if (window.LedgerThemes?.current?.() !== id) return;
        mountHoneyQuickRailObserver();
      }, { once: true });
    } else {
      queueMicrotask(() => {
        if (window.LedgerThemes?.current?.() !== id) return;
        mountHoneyQuickRailObserver();
      });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card honey-larder-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    const art = painting('purse');
    art.loading = 'lazy';
    card.append(art);
    return card;
  }

  LedgerThemes.register({...layout, id, root, extended: true, title: '林间蜂蜜储藏室', shell, catalogCard,
    styles: [...layout.styles, 'structure.css', 'pantry.css', 'shelves.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = scenes[key];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const seal = painting('seal');
      seal.className = 'honey-postmark';
      fragment.append(seal, document.createTextNode(text));
      return fragment;
    }
  });
}
