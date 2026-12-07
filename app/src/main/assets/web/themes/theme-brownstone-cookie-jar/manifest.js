'use strict';

{
  const id = 'theme-brownstone-cookie-jar';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeHd = name => root + 'assets/home-hd/' + name;
  const hdNav = {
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
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'register', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'gear', backup: 'books', 'profile-theme': 'store', 'profile-app-lock': 'privacy-lock',
    'profile-privacy': 'privacy-lock', 'profile-feedback': 'bell', 'profile-about': 'apron'
  };
  const scenes = {home: '褐石街角与曲奇钱袋', ledger: '蓝布装订账簿', manual: '柜台收银与记账键盘',
    plans: '储蓄罐与缴费日历', settings: '店铺围裙与装扮', picker: '月历索引签'};

  function picture(name) {
    const image = document.createElement('img');
    image.src = object(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function homePicture(name) {
    const image = document.createElement('img');
    image.src = homeHd(name + '.webp');
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function syncQuickRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    if (labelSpan && labelSpan.textContent !== '1·2·3伯爵数清每一分！') {
      labelSpan.textContent = '1·2·3伯爵数清每一分！';
    }
    if (third.hasAttribute('data-rail-query') && third.getAttribute('data-rail-query') !== '1·2·3伯爵数清每一分！') {
      third.setAttribute('data-rail-query', '1·2·3伯爵数清每一分！');
    }
  }

  function mountQuickRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.bcjRailObserved === '1') return;
    rail.dataset.bcjRailObserved = '1';
    syncQuickRailChip(rail);
    new MutationObserver(() => {
      if (LedgerThemes.current() !== id) return;
      syncQuickRailChip(rail);
    }).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.getElementById('home');

    const store = document.createElement('div');
    store.className = 'bcj-facade bcj-hd-header';
    store.setAttribute('aria-hidden', 'true');
    const scene = document.createElement('img');
    scene.className = 'bcj-hd-scene';
    scene.src = homeHd('header-scene.webp');
    scene.alt = '';
    scene.draggable = false;
    scene.fetchPriority = 'high';
    const signboard = document.createElement('div');
    signboard.className = 'bcj-signboard';
    signboard.innerHTML = '<span class="bcj-sign-sub">芝麻街 · 123褐石街角与</span><strong class="bcj-sign-title">曲奇记账铺</strong>';
    store.append(scene, signboard);
    home.prepend(store);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) {
      omniCopy.textContent = '搜账单 · 查功能 · 问「今年曲奇零食花多少」';
    }

    syncQuickRailChip(home.querySelector('#hub-quick-rail'));

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) {
      monthBudget.dataset.steadyLabel = '曲奇满罐 · 数字精准';
    }

    for (const entry of dom.querySelectorAll('#home .hub-service')) {
      // The reimbursement count (#hub-reimburse-count / .hub-badge) is a live sibling of the illustration.
      entry.querySelector('.hub-icon').firstElementChild.replaceWith(homePicture(entry.dataset.service));
    }

    for (const entry of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this SVG for the entry sheet. Keep both it and its button.
      const svg = entry.querySelector('.nav-face > svg');
      const isManual = entry.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 96 96');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeHd(isManual ? 'nav-manual.webp' : hdNav[entry.dataset.tab]));
      image.setAttribute('width', '96');
      image.setAttribute('height', '96');
      svg.replaceChildren(image);
      if (isManual) {
        entry.setAttribute('aria-label', '记一笔');
        if (!entry.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else {
        const text = navLabels[entry.dataset.tab];
        if (text) {
          entry.setAttribute('aria-label', text);
          const span = entry.querySelector('.nav-face > span');
          if (span) span.textContent = text;
        }
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const slot = dom.getElementById(key)?.querySelector('.profile-icon');
      if (slot) { slot.classList.add('bcj-piece'); slot.replaceChildren(picture(name)); }
    }
    const haptics = dom.querySelector('.profile-haptics-row .profile-icon');
    if (haptics) { haptics.classList.add('bcj-piece'); haptics.replaceChildren(picture('bell')); }
    dom.getElementById('t2-sticker-title').textContent = '分类图案';
    dom.getElementById('t2-rp-change').textContent = '换图案 ›';
    dom.getElementById('t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', () => {
        if (LedgerThemes.current() !== id) return;
        mountQuickRailObserver();
      }, { once: true });
    } else {
      queueMicrotask(() => {
        if (LedgerThemes.current() !== id) return;
        mountQuickRailObserver();
      });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card bcj-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="bcj-catalog-copy"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    const mark = picture('wallet');
    mark.loading = 'lazy';
    card.append(mark);
    return card;
  }

  LedgerThemes.register({...layout, id, root, extended: true, title: '街角曲奇记账铺', shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'shop.css', 'home.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment(), receipt = picture('reimburse');
      receipt.className = 'bcj-posted';
      fragment.append(receipt, document.createTextNode(text));
      return fragment;
    }
  });
}
