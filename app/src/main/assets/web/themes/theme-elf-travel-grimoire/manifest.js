'use strict';

{
  const id = 'theme-elf-travel-grimoire';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '菲伦的旅费袋', ledger: '装订在一起的旅途收支', manual: '在魔导书上记一笔',
    plans: '沿途心愿与缴费日程', settings: '旅人的行囊', picker: '翻到要看的那个月'
  };
  const chapters = {
    books: 'ledger ledger-books import backup-center about-app about-updates about-licenses-page',
    aa: 'shared-aa invite-hub',
    reimburse: 'reimbursements pending-hub screenshot-review help-feedback support-ticket-detail',
    installment: 'installments monthly-review annual-bill memory-gallery',
    calendar: 'plans cashflow-calendar payment-plans payment-editor',
    wishes: 'wish-savings goal-editor goal-detail wish-archive milestones',
    pouch: 'budget-center assets account-add asset-review-editor asset-checkup settings account-profile',
    iou: 'social-ledger', gear: 'gear-studio', stats: 'stats trend expense-category',
    credit: 'credit-cycles privacy-lock data-privacy', cooling: 'cooling-pool',
    astrolabe: 'manual global-search bill-search smart-entry recognition-settings active-hub',
    clasp: 'themes theme-preview vip-plans vip-benefits'
  };
  const menu = {
    'profile-recognition-entry': 'astrolabe', 'profile-invite-entry': 'aa',
    'profile-assets-entry': 'pouch', 'profile-memory-lane': 'calendar', backup: 'installment',
    'profile-theme': 'books', 'profile-app-lock': 'credit', 'profile-privacy': 'credit',
    'profile-feedback': 'reimburse', 'profile-about': 'wishes'
  };
  const art = name => root + 'assets/' + name + '.webp';
  function stamp(name) {
    const img = document.createElement('img');
    img.src = art(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }
  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    for (const [name, group] of Object.entries(chapters)) {
      for (const page of group.split(' ')) {
        const section = dom.getElementById(page);
        section.dataset.elfChapter = name;
      }
    }
    for (const button of dom.querySelectorAll('#home .hub-service')) {
      // The badge is a live sibling of the illustration.
      button.querySelector('.hub-icon').firstElementChild.replaceWith(stamp('home-folio/' + button.dataset.service));
    }
    for (const [key, name] of Object.entries(menu)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      icon.classList.add('elf-profile-stamp');
      icon.replaceChildren(stamp(name));
    }
    const ledgerTab = dom.querySelector('#primary-navigation [data-tab="ledger"]');
    ledgerTab.setAttribute('aria-label', '明细');
    ledgerTab.querySelector('.nav-face > span').textContent = '明细';

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the SVG used as the opening and return anchor by FluidMotion.
      const icon = button.querySelector('.nav-face > svg');
      const tab = button.dataset.tab;
      const height = tab ? 75 : 94;
      const illustration = document.createElementNS(icon.namespaceURI, 'image');
      illustration.setAttribute('href', art('home-folio/nav-' + (tab || 'manual')));
      illustration.setAttribute('width', '100');
      illustration.setAttribute('height', String(height));
      icon.setAttribute('viewBox', '0 0 100 ' + height);
      icon.replaceChildren(illustration);
    }
    const add = dom.getElementById('manual-add');
    add.setAttribute('aria-label', '记一笔');
    const addLabel = document.createElement('span');
    addLabel.textContent = '记一笔';
    add.querySelector('.nav-face').append(addLabel);
    return frame.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('article');
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.className = 'theme-card elf-grimoire-cover';
    card.innerHTML = '<div class="elf-cover-type"><strong data-theme-title></strong><span>' +
      '<b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b>' +
      '<b data-theme-available hidden>可用</b></span></div>';
    return card;
  }
  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '菲伦管账与千年旅途路费', shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/folio.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    },
    postedNotice(text) {
      const receipt = document.createDocumentFragment();
      const seal = stamp('reimburse');
      seal.className = 'elf-receipt-seal';
      receipt.append(seal, document.createTextNode(text));
      return receipt;
    }
  });
}
