'use strict';

{
  const id = 'theme-bubble-kart', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const asset = name => root + 'assets/' + name + '.webp';
  const homeArt = name => root + 'assets/home-kart/' + name;
  const scenes = {
    home: '山丘赛道与本月钱袋', ledger: '收支账单', manual: '记一笔与金额键盘',
    plans: '心愿与缴费计划', settings: '我的与装扮', picker: '选择账单月份'
  };
  const chapters = {
    paddock: 'ledger ledger-books expense-category active-hub pending-hub bill-search reimbursements social-ledger shared-aa',
    timing: 'trend stats annual-bill monthly-review cashflow-calendar installments credit-cycles',
    workshop: 'manual import smart-entry screenshot-review gear-studio',
    journey: 'plans goal-editor payment-editor goal-detail wish-archive wish-savings payment-plans milestones cooling-pool',
    garage: 'assets account-add asset-review-editor asset-checkup budget-center',
    clubhouse: 'settings account-profile themes theme-preview vip-benefits vip-plans invite-hub memory-gallery',
    service: 'recognition-settings backup-center global-search data-privacy privacy-lock about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };
  const menu = {
    'profile-assets-entry':'vault', 'profile-recognition-entry':'lens', 'profile-invite-entry':'crew',
    'profile-memory-lane':'arch', backup:'lockers', 'profile-theme':'kart-gold', 'profile-app-lock':'privacy-lock',
    'profile-privacy':'privacy-lock', 'profile-feedback':'receipt', 'profile-about':'cottage'
  };
  const nav = { home:'nav-home', ledger:'nav-ledger', plans:'nav-plans', settings:'nav-settings' };

  function illustration(name) {
    const image = document.createElement('img');
    image.src = asset('objects/' + name);
    image.alt = '';
    image.draggable = false;
    return image;
  }
  function kartHomeSprite(file) {
    const image = document.createElement('img');
    image.src = homeArt(file);
    image.alt = '';
    image.draggable = false;
    return image;
  }
  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    for (const [chapter, ids] of Object.entries(chapters)) {
      for (const page of ids.split(' ')) dom.getElementById(page).dataset.kartChapter = chapter;
    }
    const startLine = document.createElement('div');
    startLine.className = 'kart-start-line';
    startLine.setAttribute('aria-hidden', 'true');
    dom.querySelector('#home').prepend(startLine);
    const omniCopy = dom.querySelector('#home .hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年氮气加速花多少」';
    for (const tile of dom.querySelectorAll('#home .hub-service')) {
      const key = tile.dataset.service;
      const isPrimary = Boolean(tile.closest('.hub-primary'));
      // Replace the drawing, not its live reimbursement badge or the original button.
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(
        kartHomeSprite((isPrimary ? 'primary-' + key : key) + '.webp')
      );
    }
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // The measured SVG remains the real origin for the manual-sheet transition.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      image.setAttribute('href', homeArt((isManual ? 'nav-add' : nav[button.dataset.tab]) + '.webp'));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }
    for (const [key, art] of Object.entries(menu)) {
      const icon = dom.getElementById(key).querySelector('.profile-icon');
      icon.classList.add('kart-menu-icon');
      icon.replaceChildren(illustration(art));
    }
    dom.getElementById('t2-sticker-title').textContent = '分类水泡图标';
    dom.getElementById('t2-rp-change').textContent = '换图标 ›';
    dom.getElementById('t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');
    return template.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card bubble-kart-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(illustration('kart-blue'));
    return card;
  }
  LedgerThemes.register({
    ...layout, id, root, title: '繁荣山丘水泡金币', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'geometry.css', 'pit-lane.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment(), mark = illustration('receipt');
      mark.className = 'kart-posted-mark';
      notice.append(mark, document.createTextNode(text));
      return notice;
    }
  });
}
