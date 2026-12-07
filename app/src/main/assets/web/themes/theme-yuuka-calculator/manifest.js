'use strict';

{
  const id = 'theme-yuuka-calculator';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = file => root + 'assets/yuuka-home/' + file;
  const scenes = {
    home: '学院财务室与月度钱袋', ledger: '收支分录与票据档案', manual: '票据分类与计算器',
    plans: '心愿储蓄与缴费日程', settings: '财务室个人档案', picker: '账簿月份索引'
  };
  const desks = {
    books: 'ledger ledger-books monthly-review annual-bill memory-gallery',
    aa: 'shared-aa invite-hub', reimburse: 'reimbursements import screenshot-review pending-hub',
    'widget-mark': 'budget-center assets', calc: 'manual installments smart-entry',
    calendar: 'plans cashflow-calendar payment-plans payment-editor', wishes: 'wish-savings goal-editor goal-detail wish-archive',
    stats: 'stats trend expense-category asset-checkup asset-review-editor', credit: 'credit-cycles account-add',
    gift: 'social-ledger milestones', gear: 'gear-studio', cooling: 'cooling-pool',
    reader: 'recognition-settings active-hub', lens: 'global-search bill-search',
    'staff-id': 'settings account-profile about-app about-licenses-page about-updates',
    'privacy-lock': 'privacy-lock data-privacy', archive: 'backup-center', bell: 'help-feedback support-ticket-detail',
    crystal: 'themes theme-preview vip-benefits vip-plans'
  };
  const profileTools = {
    'profile-assets-entry': 'widget-mark', 'profile-recognition-entry': 'reader',
    'profile-invite-entry': 'aa', 'profile-memory-lane': 'gear', backup: 'archive',
    'profile-theme': 'palette', 'profile-app-lock': 'privacy-lock', 'profile-privacy': 'shield',
    'profile-feedback': 'bell', 'profile-about': 'staff-id'
  };
  const navSpecs = {
    home: ['nav-home.webp', 223, 212],
    ledger: ['nav-ledger.webp', 184, 222],
    manual: ['nav-add.webp', 234, 290],
    plans: ['nav-plans.webp', 208, 217],
    settings: ['nav-settings.webp', 242, 210]
  };

  function figure(key, resolve = art) {
    const image = document.createElement('img');
    image.src = resolve(key);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function mountPaceLed() {
    const host = document.getElementById('hub-month-budget');
    if (!host || host.dataset.ykLedBound) return;
    host.dataset.ykLedBound = '1';
    const sync = () => {
      const tag = host.querySelector('.hub-pin-tag');
      const track = host.querySelector('.hub-ruler-track');
      if (!tag || !track) return;
      const pct = tag.textContent.trim().split(/\s+/).pop();
      if (pct && pct.endsWith('%')) track.style.setProperty('--yk-pace', pct);
    };
    sync();
    new MutationObserver(sync).observe(host, { childList: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const office = document.createElement('div');
    office.className = 'yk-office';
    office.setAttribute('aria-hidden', 'true');
    dom.getElementById('home').prepend(office);

    const omniIcon = dom.querySelector('#hub-search .hub-omni-icon');
    if (omniIcon) omniIcon.replaceChildren(figure('reticle.svg', homeArt));

    for (const entry of dom.querySelectorAll('#home .hub-service')) {
      const isPrimary = entry.parentElement.matches('.hub-primary');
      // Only replace the illustration; reimbursement counts are a live sibling.
      entry.querySelector('.hub-icon').firstElementChild.replaceWith(
        figure((isPrimary ? 'primary-' : 'svc-') + entry.dataset.service + '.webp', homeArt)
      );
      if (isPrimary) entry.prepend(entry.querySelector('.hub-label'));
    }

    for (const [key, names] of Object.entries(desks)) {
      for (const page of names.split(' ')) {
        const region = dom.getElementById(page);
        if (!region) continue;
        region.classList.add('yk-desk');
        region.style.setProperty('--yk-emblem', 'url("' + new URL(art(key), document.baseURI).href + '")');
      }
    }
    for (const [entry, key] of Object.entries(profileTools)) {
      const slot = dom.querySelector('#' + entry + ' > .profile-icon');
      if (!slot) continue;
      slot.classList.add('yk-instrument');
      slot.replaceChildren(figure(key));
    }
    const haptics = dom.querySelector('.profile-haptics-row > .profile-icon');
    if (haptics) {
      haptics.classList.add('yk-instrument');
      haptics.replaceChildren(figure('handset'));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const spec = navSpecs[key];
      if (!spec) continue;
      const [file, w, h] = spec;
      const svg = button.querySelector('.nav-face > svg');
      // FluidMotion measures this SVG as the entry origin.
      svg.setAttribute('viewBox', '0 0 ' + w + ' ' + h);
      const inset = document.createElementNS(svg.namespaceURI, 'image');
      inset.setAttribute('href', homeArt(file));
      inset.setAttribute('width', String(w));
      inset.setAttribute('height', String(h));
      svg.replaceChildren(inset);
      if (key === 'manual') {
        if (!svg.nextElementSibling) svg.insertAdjacentHTML('afterend', '<span>记一笔</span>');
      } else if (key === 'ledger') {
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }

    dom.querySelector('#manual .manual-hero-swap-chip').textContent = '换票签 ›';
    dom.querySelector('#manual .manual-hero-sub').firstChild.textContent = '本笔票签：';
    dom.getElementById('t2-sticker-title').textContent = '分类票签';
    dom.getElementById('t2-rp-change').textContent = '更换图标 ›';
    queueMicrotask(mountPaceLed);
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card yk-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="yk-catalog-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('widget-add'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '优香计算器查账室', shell, catalogCard,
    styles: [...layout.styles, 'structural.css', 'academy.css', 'desks.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(name => [name, root + 'previews/' + name + '.webp'])),
    previewScene(name) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[name];
    },
    postedNotice(text) {
      const slip = document.createDocumentFragment();
      const seal = figure('stamp');
      seal.className = 'yk-posted-stamp';
      slip.append(seal, document.createTextNode(text));
      return slip;
    }
  });
}
