'use strict';

{
  const id = 'theme-goosecity-counter';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const homeArt = name => root + 'assets/home-goosecity/' + name + '.webp';
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings',
  };
  const sceneNames = {
    home: '鹅城钱庄', ledger: '蓝线装账簿', manual: '柜台记一笔',
    plans: '存银与缴费计划', settings: '我的账房', picker: '账簿月份'
  };
  const desks = {
    book: 'ledger ledger-books bill-search expense-category shared-aa social-ledger reimbursements',
    counting: 'stats trend monthly-review annual-bill budget-center installments credit-cycles',
    calendar: 'plans payment-editor payment-plans cashflow-calendar',
    savings: 'goal-editor goal-detail wish-archive wish-savings active-hub pending-hub cooling-pool gear-studio',
    vault: 'assets account-add asset-checkup asset-review-editor',
    receipt: 'manual import smart-entry screenshot-review global-search recognition-settings',
    cabinet: 'settings account-profile themes theme-preview vip-benefits vip-plans milestones invite-hub memory-gallery',
    archive: 'privacy-lock data-privacy backup-center about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };
  const profile = {
    'profile-recognition-entry': 'widget-voice', 'profile-invite-entry': 'gift',
    'profile-assets-entry': 'strongbox', 'profile-memory-lane': 'camera', backup: 'journal',
    'profile-theme': 'hats', 'profile-app-lock': 'privacy-lock', 'profile-privacy': 'lantern',
    'profile-feedback': 'receipt', 'profile-about': 'clerk'
  };

  function art(path, css) {
    const image = document.createElement('img');
    image.src = root + 'assets/' + path + '.webp';
    image.alt = '';
    image.draggable = false;
    if (css) image.className = css;
    return image;
  }

  function homeFigure(name, css) {
    const image = document.createElement('img');
    image.src = homeArt(name);
    image.alt = '';
    image.draggable = false;
    if (css) image.className = css;
    return image;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const third = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '公平！还是公平！') {
      span.textContent = '公平！还是公平！';
    }
    if (third.getAttribute('data-rail-query') !== '公平！还是公平！') {
      third.setAttribute('data-rail-query', '公平！还是公平！');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const budget = document.getElementById('hub-month-budget');
    if (budget && budget.dataset.gcAmountObserved !== '1') {
      const formatSpent = () => {
        const spent = budget.querySelector('.hub-story-row > span:first-child b');
        if (!spent) return; // Unconfigured budgets do not have a spending summary.
        const amount = Number(spent.textContent.replace(/[¥,\s]/g, ''));
        spent.textContent = '¥' + amount.toLocaleString('zh-CN', {
          minimumFractionDigits: 2, maximumFractionDigits: 2,
        });
      };
      budget.dataset.gcAmountObserved = '1';
      new MutationObserver(formatSpent).observe(budget, { childList: true });
      formatSpent();
    }
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.gcRailObserved === '1') return;
    liveRail.dataset.gcRailObserved = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = base.shell(pages, assets);
    const dom = frame.content;
    for (const [desk, ids] of Object.entries(desks)) {
      for (const name of ids.split(' ')) dom.getElementById(name).dataset.gcDesk = desk;
    }

    const home = dom.getElementById('home');
    if (home) {
      const header = homeFigure('diaolou-train-header', 'gc-diaolou-header');
      header.width = 1440;
      header.height = 420;
      header.fetchPriority = 'high';
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「怎么站着把钱省下？」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '公平公正·节奏极稳';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        // The next sibling, when present, is the controller-owned #hub-reimburse-count badge.
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) {
          first.replaceWith(homeFigure(button.dataset.service));
        }
      }
    }

    for (const [entry, name] of Object.entries(profile)) {
      const well = dom.getElementById(entry).querySelector('.profile-icon');
      well.classList.add('gc-profile-piece');
      well.replaceChildren(art('objects/' + name));
    }
    const haptics = dom.querySelector('.profile-haptics-row .profile-icon');
    haptics.classList.add('gc-profile-piece');
    haptics.replaceChildren(art('objects/bell'));

    const nav = dom.getElementById('primary-navigation');
    for (const button of nav.querySelectorAll('.nav-item')) {
      // Keep the original SVG: it supplies the measured launch origin for FluidMotion.
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const iconName = isManual ? 'nav-manual' : navIcons[button.dataset.tab];
      if (!iconName) continue;
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeArt(iconName));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(image);
      if (button.dataset.tab === 'home') {
        image.setAttribute('x', '8');
        image.setAttribute('width', '48');
        image.setAttribute('preserveAspectRatio', 'none');
      }

      if (isManual) {
        svg.setAttribute('viewBox', '0 0 164 136');
        image.setAttribute('width', '164');
        image.setAttribute('height', '136');
        image.setAttribute('preserveAspectRatio', 'none');
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
      }
    }

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card gc-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(art('objects/coin-jar'));
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, extended: true, title: '鹅城账房', shell, catalogCard,
    styles: [...base.styles, 'layout.css', 'counter.css', 'home.css', 'home-goosecity.css'],
    preview: Object.fromEntries(Object.keys(sceneNames).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = sceneNames[scene];
      const material = document.getElementById('t2-dock-sub');
      if (material) material.textContent = '蓝布账簿 · 银元铜罐 · 紫铜锅盖';
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment();
      notice.append(art('objects/receipt', 'gc-posted'), document.createTextNode(text));
      return notice;
    }
  });
}
