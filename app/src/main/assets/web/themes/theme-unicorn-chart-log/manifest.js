'use strict';

{
  const id = 'theme-unicorn-chart-log', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const homeChart = name => root + 'assets/home-chart/' + name;
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp'
  };
  const QUICK_TREASURE_LABEL = '三张羊皮纸合璧寻宝！';
  const scenes = {
    home: '港口钱袋与待办', ledger: '航海账簿', manual: '记一笔与罗盘键盘',
    plans: '心愿与缴费', settings: '我的航海手册', picker: '账簿月份'
  };
  const stations = {
    logbook: 'ledger ledger-books bill-search expense-category shared-aa social-ledger ledger-lifecycle',
    scales: 'stats trend monthly-review annual-bill asset-checkup',
    receipt: 'reimbursements pending-hub import screenshot-review statement-reconcile',
    purse: 'budget-center installments credit-cycles',
    datebook: 'plans payment-editor payment-plans cashflow-calendar',
    jar: 'goal-editor goal-detail wish-archive wish-savings active-hub',
    'privacy-lock': 'assets account-add asset-review-editor privacy-lock data-privacy backup-center',
    'adding-desk': 'manual smart-entry recognition-settings',
    lens: 'global-search gear-studio memory-gallery',
    snowy: 'settings account-profile invite-hub milestones cooling-pool',
    ship: 'themes theme-preview vip-benefits vip-plans about-app about-updates about-licenses-page',
    buoy: 'help-feedback support-ticket-detail'
  };
  const profile = {
    'profile-assets-entry': 'privacy-lock', 'profile-recognition-entry': 'widget-voice', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'gear', backup: 'logbook', 'profile-theme': 'chart', 'profile-app-lock': 'privacy-lock',
    'profile-privacy': 'beacon', 'profile-feedback': 'buoy', 'profile-about': 'ship'
  };

  function art(name) {
    const el = document.createElement('img');
    el.src = root + 'assets/objects/' + name + '.webp';
    el.alt = '';
    el.draggable = false;
    return el;
  }

  function chartArt(name) {
    const el = document.createElement('img');
    el.src = homeChart(name + '.webp');
    el.alt = '';
    el.draggable = false;
    return el;
  }

  function syncQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const thirdLabel = chips[2]?.querySelector('.hub-rail-face > span');
    if (thirdLabel && thirdLabel.textContent !== QUICK_TREASURE_LABEL) {
      thirdLabel.textContent = QUICK_TREASURE_LABEL;
    }
  }

  let observedRail = null;
  const quickRailObserver = new MutationObserver(() => {
    if (window.LedgerThemes?.current?.() !== id) return;
    syncQuickRail(document.getElementById('hub-quick-rail'));
  });

  function bindQuickRailObserver() {
    if (window.LedgerThemes?.current?.() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    syncQuickRail(rail);
    if (observedRail !== rail) {
      quickRailObserver.disconnect();
      quickRailObserver.observe(rail, { childList: true, subtree: true });
      observedRail = rail;
    }
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
  } else {
    queueMicrotask(bindQuickRailObserver);
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.getElementById('home');

    const windowHeader = document.createElement('div');
    windowHeader.className = 'uc-window-header';
    windowHeader.setAttribute('aria-hidden', 'true');
    home.prepend(windowHeader);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「环球探险差旅花了多少」';

    syncQuickRail(home.querySelector('#hub-quick-rail'));
    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '航向精准 · 宝藏锁定';

    for (const button of home.querySelectorAll('.hub-service[data-service]')) {
      // Only replace the illustration. The reimbursement count (#hub-reimburse-count) is a live sibling.
      button.querySelector('.hub-icon > :first-child').replaceWith(chartArt(button.dataset.service));
    }

    for (const [piece, ids] of Object.entries(stations)) {
      for (const page of ids.split(' ')) {
        const screen = dom.getElementById(page);
        if (screen) {
          const url = new URL(assets + 'objects/' + piece + '.webp', document.baseURI);
          screen.style.setProperty('--uc-piece', 'url("' + url.href + '")');
        }
      }
    }

    for (const [key, piece] of Object.entries(profile)) {
      const slot = dom.getElementById(key).querySelector('.profile-icon');
      slot.classList.add('uc-icon');
      slot.replaceChildren(art(piece));
    }
    const haptic = dom.querySelector('.profile-haptics-row .profile-icon');
    haptic.classList.add('uc-icon');
    haptic.replaceChildren(art('signal'));

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures .nav-face > svg as the launch origin; keep the SVG element intact.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeChart(isManual ? 'nav-manual.webp' : nav[button.dataset.tab]));
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const existing = button.querySelector('.nav-face > span');
        if (existing) {
          existing.textContent = '记一笔';
        } else {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    dom.getElementById('t2-sticker-title').textContent = '分类图案';
    dom.getElementById('t2-rp-change').textContent = '换图案 ›';
    dom.getElementById('t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card uc-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    const ship = art('ship');
    ship.loading = 'lazy';
    card.append(ship);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '白雪与独角兽号藏宝图', shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/album.css', 'foundation/harbour.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
      const material = document.getElementById('t2-dock-sub');
      if (material) material.textContent = '海蓝清线 · 三段航海图 · 黄铜罗盘';
    },
    postedNotice(text) {
      const receipt = art('receipt');
      receipt.className = 'uc-receipt';
      const fragment = document.createDocumentFragment();
      fragment.append(receipt, document.createTextNode(text));
      return fragment;
    }
  });
}
