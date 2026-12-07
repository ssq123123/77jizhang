'use strict';

{
  const id = 'theme-arles-sunflowers';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const homeArt = name => root + 'assets/arles-home/' + name + '.webp';
  const scenes = {
    home: '麦田与亚麻钱袋', ledger: '棉纸收支明细', manual: '画室记账台',
    plans: '麦穗心愿与缴费计划', settings: '向日葵画室', picker: '纸页月历'
  };
  const desks = {
    journal: 'ledger expense-category ledger-books social-ledger shared-aa reimbursements bill-search',
    calendar: 'plans cashflow-calendar credit-cycles installments payment-plans payment-editor',
    harvest: 'stats trend monthly-review annual-bill budget-center',
    chest: 'assets account-add asset-checkup asset-review-editor',
    wishes: 'goal-editor goal-detail wish-archive wish-savings cooling-pool gear-studio active-hub pending-hub',
    tools: 'manual smart-entry import screenshot-review global-search recognition-settings',
    cabinet: 'settings account-profile themes theme-preview vip-benefits vip-plans milestones invite-hub memory-gallery',
    archive: 'privacy-lock data-privacy backup-center about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };
  const profile = {
    'profile-assets-entry': 'chest', 'profile-recognition-entry': 'lens', 'profile-invite-entry': 'envelope',
    'profile-memory-lane': 'journal', backup: 'archive', 'profile-theme': 'sunflowers',
    'profile-app-lock': 'lock', 'profile-privacy': 'lock', 'profile-feedback': 'microphone', 'profile-about': 'nav-home'
  };
  const navSizes = { home: [250, 217], ledger: [192, 265], manual: [250, 251], plans: [206, 277], settings: [256, 163] };

  function stillLife(name, resolve = n => root + 'art/' + n + '.webp') {
    const image = document.createElement('img');
    image.src = resolve(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    for (const [desk, names] of Object.entries(desks)) {
      for (const name of names.split(' ')) dom.getElementById(name).dataset.arlesDesk = desk;
    }

    const omniCopy = dom.querySelector('#hub-search .hub-omni-copy');
    if (omniCopy) omniCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年颜料与咖啡多少」';

    for (const tile of dom.querySelectorAll('#home .hub-service[data-service]')) {
      // The live reimbursement badge is a sibling, not part of the painting.
      const isPrimary = Boolean(tile.closest('.hub-primary'));
      const key = (isPrimary ? 'primary-' : 'prop-') + tile.dataset.service;
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(stillLife(key, homeArt));
    }

    for (const tab of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const add = tab.id === 'manual-add';
      const key = add ? 'manual' : tab.dataset.tab;
      const [w, h] = navSizes[key] || [80, 64];
      const svg = tab.querySelector('.nav-face > svg');
      const icon = document.createElementNS(svg.namespaceURI, 'image');
      icon.setAttribute('href', homeArt('nav-' + key));
      icon.setAttribute('width', String(w));
      icon.setAttribute('height', String(h));
      // FluidMotion uses this same SVG's bounds as the origin of the entry sheet.
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      svg.replaceChildren(icon);
      if (add) {
        if (!svg.nextElementSibling) svg.insertAdjacentHTML('afterend', '<span>记一笔</span>');
      } else if (tab.dataset.tab === 'ledger') {
        tab.setAttribute('aria-label', '明细');
        tab.querySelector('.nav-face > span').textContent = '明细';
      }
    }

    for (const [key, object] of Object.entries(profile)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      const image = stillLife(object);
      image.className = 'profile-icon arles-profile-icon';
      icon.replaceWith(image);
    }
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card arles-sunflowers-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(stillLife('sunflowers'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '向日葵与阿尔勒金色麦田', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'inherited.css', 'studio.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[key];
      const sub = document.getElementById('t2-dock-sub');
      if (sub) sub.textContent = '钴蓝釉彩 · 金色麦田 · 棉浆纸';
    },
    postedNotice(text) {
      const receipt = document.createDocumentFragment();
      const seal = stillLife('envelope');
      seal.className = 'arles-posted-seal';
      receipt.append(seal, document.createTextNode(text));
      return receipt;
    }
  });
}
