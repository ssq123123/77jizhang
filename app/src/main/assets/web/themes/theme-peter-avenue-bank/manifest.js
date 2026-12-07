'use strict';

{
  const id = 'theme-peter-avenue-bank';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-roco/' + name + '.webp';
  const scenes = {
    home: '彼得大道与月度钱袋', ledger: '银行收支簿', manual: '柜台记账与金额键盘',
    plans: '心愿宠物蛋与缴费日历', settings: '我的银行柜台', picker: '选择账簿月份'
  };
  const departments = {
    archive: 'ledger ledger-books import annual-bill memory-gallery monthly-review backup-center',
    clearing: 'reimbursements active-hub pending-hub shared-aa social-ledger screenshot-review',
    counter: 'manual smart-entry recognition-settings global-search bill-search',
    nursery: 'plans wish-savings goal-editor goal-detail wish-archive milestones',
    calendar: 'cashflow-calendar payment-editor payment-plans installments credit-cycles',
    vault: 'assets account-add asset-review-editor asset-checkup budget-center privacy-lock data-privacy',
    survey: 'stats trend expense-category gear-studio cooling-pool',
    teller: 'settings account-profile vip-benefits vip-plans themes theme-preview invite-hub help-feedback support-ticket-detail about-app about-updates about-licenses-page'
  };
  const nav = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };
  const navBoxes = { home: [168, 124], ledger: [119, 93], plans: [123, 100], settings: [156, 105] };
  const menu = {
    'profile-recognition-entry': 'lens', 'profile-invite-entry': 'gift', 'profile-memory-lane': 'journal', 'profile-assets-entry': 'purse',
    backup: 'books', 'profile-theme': 'wishes', 'profile-app-lock': 'privacy-lock',
    'profile-privacy': 'privacy-lock', 'profile-feedback': 'quill', 'profile-about': 'branch'
  };
  function figure(src, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = src;
    img.alt = '';
    img.draggable = false;
    return img;
  }

  class BankSearchRail extends HTMLElement {
    connectedCallback() {
      const decorate = () => {
        // The first chip can become a real, actionable pending task on refresh.
        const last = this.querySelector('.hub-rail-chip:last-child');
        if (!last) return;
        last.dataset.railQuery = '洛克贝';
        last.querySelector('.hub-rail-face > span').textContent = '星光守护·金库闪耀';
      };
      this.observer = new MutationObserver(decorate);
      this.observer.observe(this, { childList: true });
      decorate();
    }
    disconnectedCallback() { this.observer.disconnect(); }
  }
  if (!customElements.get('pab-search-rail')) customElements.define('pab-search-rail', BankSearchRail);

  class RocoBankVault extends HTMLElement {
    connectedCallback() {
      const decorate = () => {
        const hero = this.querySelector('.hub-clay-art, .hub-unconf-art');
        if (hero) hero.src = homeArt('cockpit-hero');
        const spent = this.querySelector('.hub-story-row > span:first-child b');
        if (spent) spent.textContent = spent.textContent.replace(/^(¥[\d,]+)$/, '$1.00');
        for (const value of this.querySelectorAll('.hub-hero-figure, .hub-safe-val')) {
          value.style.setProperty('--digits', value.textContent.length);
        }
      };
      this.observer = new MutationObserver(decorate);
      this.observer.observe(this, { childList: true });
      decorate();
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
  }
  if (!customElements.get('roco-bank-vault')) {
    customElements.define('roco-bank-vault', RocoBankVault);
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.getElementById('home');

    if (home) {
      home.classList.add('pab-bank-home');
      const header = document.createElement('div');
      header.className = 'pab-roco-header';
      const sceneImg = figure(homeArt('scene-header'), 'pab-roco-scene');
      sceneImg.alt = '彼得大道魔法银行';
      sceneImg.setAttribute('fetchpriority', 'high');
      header.append(sceneImg);
      home.prepend(header);
      home.querySelector('.hub-omni-icon').remove();

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「魔法银行存了多少洛克贝」';
      }

      const oldRail = home.querySelector('#hub-quick-rail');
      const rail = document.createElement('pab-search-rail');
      for (const { name, value } of oldRail.attributes) rail.setAttribute(name, value);
      rail.append(...oldRail.childNodes);
      oldRail.replaceWith(rail);

      const motto = document.createElement('p');
      motto.className = 'pab-motto';
      motto.textContent = '孵化传说星光宠物蛋储蓄池 · 每一枚带翅膀的金币都被温柔守护';
      home.querySelector('.hub-sticky-head').after(motto);
      home.querySelector('#hub-feed').after(home.querySelector('.hub-crown-actions'));

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        // Keep the live reimbursement badge sibling untouched.
        button.querySelector('.hub-icon').firstElementChild.replaceWith(figure(homeArt(button.dataset.service)));
      }

      const host = dom.getElementById('hub-month-budget');
      if (host) {
        const vault = document.createElement('roco-bank-vault');
        vault.id = host.id;
        vault.className = host.className;
        vault.dataset.steadyLabel = '魔力充沛·金库生辉';
        host.replaceWith(vault);
      }
    }

    for (const [name, list] of Object.entries(departments)) {
      for (const page of list.split(' ')) {
        const el = dom.getElementById(page);
        if (el) el.dataset.bankRoom = name;
      }
    }

    for (const [menuId, name] of Object.entries(menu)) {
      const icon = dom.querySelector('#' + menuId + ' > .profile-icon');
      if (icon) {
        icon.classList.add('pab-menu-art');
        icon.replaceChildren(figure(object(name)));
      }
    }

    const dock = dom.getElementById('primary-navigation');
    dock.classList.add('pab-bank-dock');
    for (const button of dock.querySelectorAll('.nav-item')) {
      // Keep this SVG: it is the measured origin of the real FluidMotion sheet.
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const paint = document.createElementNS(svg.namespaceURI, 'image');
      const [width, height] = isManual ? [225, 144] : navBoxes[button.dataset.tab];
      paint.setAttribute('href', homeArt(isManual ? 'nav-add' : nav[button.dataset.tab]));
      paint.setAttribute('width', width);
      paint.setAttribute('height', height);
      paint.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      svg.setAttribute('viewBox', `0 0 ${width} ${height}`);
      svg.style.setProperty('--glyph-w', width);
      svg.style.setProperty('--glyph-h', height);
      svg.replaceChildren(paint);

      const tabLabels = { home: '首页', ledger: '明细', plans: '计划', settings: '我的' };
      const labelText = isManual ? '记一笔' : tabLabels[button.dataset.tab];
      if (labelText) {
        button.setAttribute('aria-label', labelText);
        let span = svg.nextElementSibling;
        if (!span) {
          span = document.createElement('span');
          svg.after(span);
        }
        span.textContent = labelText;
      }
    }

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'theme-card pab-catalog';
    card.innerHTML = '<span class="pab-catalog-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></span>';
    const mascot = figure(object('widget-mark'));
    mascot.loading = 'lazy';
    card.append(mascot);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '彼得大道银行', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'foundation/controls.css', 'foundation/bank.css', 'home.css', 'home-roco.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(key) {
      // The classic gallery shows the same screenshots but has no extended caption.
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment();
      const receipt = figure(object('receipt'));
      receipt.className = 'pab-receipt';
      notice.append(receipt, document.createTextNode(text));
      return notice;
    }
  });
}
