'use strict';

{
  const id = 'theme-alchemy-watch';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/' + name + '.webp';
  const hdArt = name => root + 'assets/home-hd/' + name + '.webp';
  const scenes = {
    home: '工坊月度钱袋', ledger: '维修收支票簿', manual: '怀表记一笔与机械键盘',
    plans: '铁路时刻与储蓄计划', settings: '修理师档案', picker: '票簿月份索引'
  };
  const chapters = {
    tickets: 'ledger import screenshot-review reimbursements ledger-books expense-category active-hub pending-hub bill-search',
    drawing: 'stats trend annual-bill monthly-review assets account-add asset-checkup asset-review-editor budget-center gear-studio',
    railway: 'plans goal-detail goal-editor wish-archive payment-editor installments social-ledger credit-cycles shared-aa payment-plans wish-savings cashflow-calendar cooling-pool',
    bench: 'manual smart-entry global-search recognition-settings help-feedback support-ticket-detail',
    archive: 'settings account-profile about-app about-updates about-licenses-page data-privacy privacy-lock backup-center vip-plans vip-benefits themes theme-preview invite-hub milestones memory-gallery'
  };
  const hdNav = {home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings'};
  const tools = {
    '#profile-assets-entry':'objects/strongbox', '#profile-recognition-entry':'objects/inspection',
    '#profile-invite-entry':'entries/gift', '#profile-memory-lane':'objects/camera', '#backup':'objects/case',
    '#profile-theme':'objects/closed-watch', '.profile-haptics-row':'objects/automail',
    '#profile-app-lock':'objects/privacy-lock', '#profile-privacy':'objects/privacy-lock',
    '#profile-feedback':'objects/repair-ticket', '#profile-about':'objects/station'
  };

  function piece(name) {
    const image = document.createElement('img');
    image.src = art(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function hdPiece(name) {
    const image = document.createElement('img');
    image.src = hdArt(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function syncQuickRail(scope) {
    const chips = scope.querySelectorAll('#hub-quick-rail .hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    if (third.dataset.railQuery !== '等价交换收支平衡吗') {
      third.dataset.railQuery = '等价交换收支平衡吗';
    }
    const label = third.querySelector('.hub-rail-face > span:last-child');
    if (label && label.textContent !== '等价交换法则') {
      label.textContent = '等价交换法则';
    }
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = base.shell(pages, assets);
    const dom = frame.content;
    const home = dom.getElementById('home');

    const studyBanner = document.createElement('div');
    studyBanner.className = 'aw-study-banner';
    studyBanner.setAttribute('aria-hidden', 'true');
    home.prepend(studyBanner);

    const omniIcon = home.querySelector('.hub-omni-icon');
    if (omniIcon) omniIcon.replaceChildren();

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.innerHTML = '搜账单·查<b>功能</b>·问「等价交换收支平衡吗」';

    syncQuickRail(home);

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '等价交换 · 收支守恒';

    for (const [leaf, pagesInChapter] of Object.entries(chapters)) {
      for (const key of pagesInChapter.split(' ')) dom.getElementById(key).dataset.awLeaf = leaf;
    }

    for (const tile of home.querySelectorAll('.hub-service')) {
      const isPrimary = Boolean(tile.closest('.hub-primary'));
      // Preserve #hub-reimburse-count.hub-badge as live sibling inside .hub-icon.
      tile.querySelector('.hub-icon > :first-child').replaceWith(
        hdPiece((isPrimary ? 'pri-' : 'sec-') + tile.dataset.service)
      );
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Preserve <svg> inside .nav-face for FluidMotion geometry measurement.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', hdArt(isManual ? 'nav-manual' : hdNav[button.dataset.tab]));
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      } else if (button.dataset.tab === 'plans') {
        button.setAttribute('aria-label', '计划');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '计划';
      }
    }

    for (const [selector, name] of Object.entries(tools)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      well.classList.add('aw-part');
      well.replaceChildren(piece(name));
    }

    document.addEventListener('DOMContentLoaded', () => {
      const rail = document.getElementById('hub-quick-rail');
      if (!rail) return;
      const keepLawChip = () => {
        if (LedgerThemes.current() === id) syncQuickRail(document);
      };
      keepLawChip();
      new MutationObserver(keepLawChip).observe(rail, {childList: true});
    }, {once: true});

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.className = 'theme-card aw-catalog';
    card.innerHTML = '<div class="aw-catalog-copy"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(piece('objects/closed-watch'));
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, extended:true, title:'等价交换银怀表', shell, catalogCard,
    styles:[...base.styles, 'geometry.css', 'workshop.css', 'pages.css', 'home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const stamp = piece('objects/repair-ticket');
      stamp.className = 'aw-posted';
      fragment.append(stamp, document.createTextNode(text));
      return fragment;
    }
  });
}
