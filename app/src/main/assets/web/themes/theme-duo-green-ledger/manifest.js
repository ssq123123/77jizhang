'use strict';

{
  const id = 'theme-duo-green-ledger';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/' + name + '.webp';
  const homeHdArt = name => root + 'assets/home-hd/' + name;
  const title = '小绿鸟多儿催记账连胜挑战';
  const scenes = {
    home: '投币钱袋与快捷入口', ledger: '收支明细与分类徽章',
    manual: '分类选择与厚底金额键盘', plans: '心愿储蓄与缴费计划',
    settings: '我的账本工具', picker: '按月份查看明细'
  };
  const chapters = {
    ledger: 'ledger expense-category trend stats active-hub pending-hub bill-search ledger-books',
    plans: 'plans goal-editor goal-detail payment-editor wish-archive wish-savings payment-plans cashflow-calendar',
    money: 'assets account-add asset-checkup asset-review-editor budget-center annual-bill monthly-review',
    tools: 'social-ledger shared-aa reimbursements installments cooling-pool gear-studio credit-cycles',
    forms: 'manual import smart-entry screenshot-review',
    profile: 'settings account-profile themes theme-preview vip-benefits vip-plans milestones invite-hub memory-gallery',
    care: 'recognition-settings backup-center global-search data-privacy privacy-lock about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };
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

  function img(name) {
    const el = document.createElement('img');
    el.src = art(name);
    el.alt = '';
    el.draggable = false;
    return el;
  }

  function homeImg(name) {
    const el = document.createElement('img');
    el.src = homeHdArt(name + '.webp');
    el.alt = '';
    el.draggable = false;
    return el;
  }

  function syncDuoQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    const targetText = '365天记账不断签！';
    if (labelSpan && labelSpan.textContent !== targetText) {
      labelSpan.textContent = targetText;
    }
    if (third.dataset.railQuery !== '连续打卡') {
      third.dataset.railQuery = '连续打卡';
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

  let duoRailObserver = null;
  function mountDuoQuickRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    suppressDevSseDisconnectToast();
    if (document.body && document.body.dataset.duoDevGuard !== '1') {
      document.body.dataset.duoDevGuard = '1';
      new MutationObserver(() => {
        if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() === id) {
          suppressDevSseDisconnectToast();
        }
      }).observe(document.body, { childList: true, subtree: true });
    }
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    syncDuoQuickRail(rail);
    if (duoRailObserver) duoRailObserver.disconnect();
    duoRailObserver = new MutationObserver(() => {
      if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() === id) {
        syncDuoQuickRail(rail);
      }
    });
    duoRailObserver.observe(rail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    for (const [chapter, screens] of Object.entries(chapters)) {
      for (const screen of screens.split(' ')) dom.getElementById(screen).dataset.duoChapter = chapter;
    }

    const home = dom.querySelector('#home');
    if (home) {
      const hdHeader = document.createElement('div');
      hdHeader.className = 'duo-hd-header';
      hdHeader.setAttribute('aria-hidden', 'true');
      hdHeader.innerHTML = '<div class="duo-bubble-text"><span>今天记一笔了吗？</span><span>别断连胜哦！</span></div>';
      home.prepend(hdHeader);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「连续打卡省钱多少天了」';
      }

      syncDuoQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '连胜稳守 · 钻石晋级区';
      }
    }

    for (const service of dom.querySelectorAll('#home .hub-service')) {
      // Only the object changes. The live reimbursement count (#hub-reimburse-count) remains its sibling.
      service.querySelector('.hub-icon').firstElementChild.replaceWith(homeImg(service.dataset.service));
    }

    // Preserve the SVG measured by FluidMotion, and render crisp @3x 3D icons + 5 labels in the bottom dock.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const face = document.createElementNS(svg.namespaceURI, 'image');
      if (isManual) {
        svg.setAttribute('viewBox', '0 0 96 96');
        face.setAttribute('href', homeHdArt('nav-manual.webp'));
        face.setAttribute('width', '96');
        face.setAttribute('height', '96');
        svg.replaceChildren(face);
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else {
        svg.setAttribute('viewBox', '0 0 64 64');
        face.setAttribute('href', homeHdArt(navIcons[button.dataset.tab]));
        face.setAttribute('width', '64');
        face.setAttribute('height', '64');
        svg.replaceChildren(face);
        const text = navLabels[button.dataset.tab];
        if (text) {
          button.setAttribute('aria-label', text);
          const span = button.querySelector('.nav-face > span');
          if (span) span.textContent = text;
        }
      }
    }

    const profileIcons = {
      'profile-assets-entry':'budget','profile-recognition-entry':'objects/voice','profile-invite-entry':'aa',
      'profile-memory-lane':'books','backup':'objects/ledger-book','profile-theme':'objects/feather',
      'profile-app-lock':'objects/shield','profile-privacy':'objects/shield','profile-feedback':'objects/receipt',
      'profile-about':'duo-bank'
    };
    for (const [item, asset] of Object.entries(profileIcons)) {
      const well = dom.getElementById(item).querySelector('.profile-icon');
      well.classList.add('duo-tool');
      well.replaceChildren(img(asset));
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', () => {
        if (LedgerThemes.current() === id) mountDuoQuickRailObserver();
      }, { once: true });
    } else {
      queueMicrotask(() => {
        if (LedgerThemes.current() === id) mountDuoQuickRailObserver();
      });
    }

    return frame.innerHTML;
  }

  function catalogCard() {
    const el = document.createElement('article');
    el.className = 'theme-card duo-green-ledger-card';
    el.tabIndex = 0;
    el.setAttribute('role','button');
    el.innerHTML = '<div class="duo-catalog-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    el.append(img('duo-bank'));
    return el;
  }

  LedgerThemes.register({
    ...layout, id, title, root, extended:true, shell, catalogCard,
    styles:[...layout.styles,'layout.css','surfaces.css','home.css','home-hd.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(scene => [scene,root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[scene];
      const dock = document.getElementById('t2-dock-sub');
      if (dock) dock.textContent = '保留账本、预算与历史明细';
    },
    postedNotice(text) {
      // Invoked by the shared controller only after a successful write. No rewards or sound.
      const receipt = document.createDocumentFragment();
      const mark = img('reimburse');
      mark.className = 'duo-posted-mark';
      receipt.append(mark,document.createTextNode(text));
      return receipt;
    }
  });
}
