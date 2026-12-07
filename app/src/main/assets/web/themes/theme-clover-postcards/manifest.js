'use strict';

{
  const id = 'theme-clover-postcards';
  const pack = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => pack + 'assets/' + name + '.webp';
  const homeHd = name => pack + 'assets/home-hd/' + name + '.webp';
  const navLabels = {
    home: '首页',
    ledger: '明细',
    manual: '记一笔',
    plans: '计划',
    settings: '我的'
  };
  const chapters = {
    postcard: 'ledger expense-category trend stats bill-search ledger-books reimbursements active-hub pending-hub',
    writing: 'import manual screenshot-review smart-entry',
    picnic: 'plans goal-editor goal-detail wish-archive payment-editor budget-center wish-savings payment-plans cashflow-calendar shared-aa social-ledger installments credit-cycles gear-studio cooling-pool',
    satchel: 'assets account-add asset-checkup asset-review-editor monthly-review annual-bill',
    postoffice: 'global-search backup-center recognition-settings data-privacy privacy-lock help-feedback support-ticket-detail',
    passport: 'settings account-profile vip-benefits vip-plans themes theme-preview invite-hub milestones memory-gallery about-app about-licenses-page about-updates'
  };
  const toolsArt = {
    'profile-assets-entry': 'objects/purse-abacus', 'profile-recognition-entry': 'objects/widget-voice',
    'profile-invite-entry': 'gift', 'profile-memory-lane': 'task-camera', backup: 'objects/letter-bundle',
    'profile-theme': 'objects/field-ledger', 'profile-app-lock': 'objects/privacy-lock',
    'profile-privacy': 'category-icons/insurance', 'profile-feedback': 'objects/mailbox', 'profile-about': 'nav-home'
  };
  const scenes = {
    home: '旅蛙小院与钱袋', ledger: '旅途明信片账单', manual: '邮票分类与手账键盘',
    plans: '便当包袱与行程计划', settings: '旅蛙护照与邮务工具', picker: '三叶草月份手账'
  };

  function picture(name) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = name.startsWith('category-icons/') ? pack + 'assets/' + name + '.png' : art(name);
    return img;
  }

  function applyCloverRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const label = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face');
    if (label && label.textContent !== '拔四叶草攒旅费') {
      label.textContent = '拔四叶草攒旅费';
    }
  }

  function mountCloverQuickRail() {
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.cloverRailMounted === '1') return;
    rail.dataset.cloverRailMounted = '1';
    const sync = () => {
      if (LedgerThemes.current() === id) applyCloverRailChip(rail);
    };
    sync();
    new MutationObserver(sync).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;

    for (const [chapter, ids] of Object.entries(chapters)) {
      for (const screen of dom.querySelectorAll(ids.split(' ').map(item => '#' + item).join(','))) {
        screen.dataset.cloverChapter = chapter;
      }
    }

    const home = dom.querySelector('#home');
    if (home && !home.querySelector('.cp-courtyard-banner')) {
      const banner = document.createElement('div');
      banner.className = 'cp-courtyard-banner';
      banner.setAttribute('aria-hidden', 'true');
      home.prepend(banner);
    }

    const omniCopy = dom.querySelector('#hub-search .hub-omni-copy');
    if (omniCopy) {
      omniCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年旅行车票花多少」';
    }

    applyCloverRailChip(dom.querySelector('#hub-quick-rail'));

    const monthBudget = dom.querySelector('#hub-month-budget');
    if (monthBudget) {
      monthBudget.dataset.steadyLabel = '行囊充实 · 安心远行';
    }

    for (const button of dom.querySelectorAll('#home .hub-service')) {
      const isPrimary = Boolean(button.closest('.hub-primary'));
      const img = document.createElement('img');
      img.alt = '';
      img.draggable = false;
      img.src = homeHd((isPrimary ? 'pri-' : 'sec-') + button.dataset.service);
      // Keep the separate live reimbursement badge (#hub-reimburse-count.hub-badge), including its hidden state.
      button.querySelector('.hub-icon').firstElementChild.replaceWith(img);
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // The existing SVG is the measured origin of the manual-entry transition.
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeHd('nav-' + key));
      image.setAttribute('width', '256');
      image.setAttribute('height', '256');
      svg.setAttribute('viewBox', '0 0 256 256');
      svg.replaceChildren(image);

      const text = navLabels[key];
      if (text) {
        let span = button.querySelector('.nav-face > span');
        if (!span) {
          span = document.createElement('span');
          svg.after(span);
        }
        span.textContent = text;
        if (key !== 'manual') {
          button.setAttribute('aria-label', text);
        }
      }
    }

    for (const [key, name] of Object.entries(toolsArt)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      icon.classList.add('clover-mail-tool');
      icon.replaceChildren(picture(name));
    }
    const hapticIcon = dom.querySelector('#settings .profile-haptics-row > .profile-icon');
    hapticIcon.classList.add('clover-mail-tool');
    hapticIcon.replaceChildren(picture('category-icons/phone'));
    dom.querySelector('.manual-hero-swap-chip').textContent = '换邮票 ›';
    dom.querySelector('.manual-hero-sub').firstChild.nodeValue = '本笔邮票：';
    dom.querySelector('#t2-sticker-title').textContent = '分类邮票册';
    dom.querySelector('#t2-sticker-shelf').setAttribute('aria-label', '精选分类邮票');
    dom.querySelector('#t2-rp-change').textContent = '换邮票 ›';

    queueMicrotask(mountCloverQuickRail);
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card clover-postcards-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="clover-postcards-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    const frog = document.createElement('img');
    frog.alt = '';
    frog.src = art('traveller');
    card.append(frog);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title: '旅行青蛙', extended: true, shell, catalogCard,
    root: pack,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/stationery.css', 'pages/travel-journal.css', 'overlays/field-kit.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, pack + 'previews/' + key + '.webp'])),
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const seal = picture('objects/postmaster');
      seal.className = 'clover-posted-seal';
      fragment.append(seal, document.createTextNode(text));
      return fragment;
    },
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
      if (caption && scene === 'manual' && typeof window.LedgerNative?.auditionCloverPostcards === 'function') {
        const listen = document.createElement('button');
        listen.type = 'button';
        listen.className = 'clover-postcards-audition';
        listen.textContent = '试听邮戳';
        listen.onclick = () => { listen.textContent = window.LedgerNative.auditionCloverPostcards(); };
        caption.append(' ', listen);
      }
      const title = document.getElementById('t2-dock-title-text');
      const detail = document.getElementById('t2-dock-sub');
      const customize = document.getElementById('t2-preview-customize');
      if (customize && LedgerThemes.current() === id) customize.textContent = '去换邮票 ›';
      if (title) title.textContent = LedgerThemes.current() === id ? '正在使用旅行青蛙' : '旅行青蛙';
      if (detail) detail.textContent = '账本、预算与记录保持不变';
    }
  });
}
