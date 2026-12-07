'use strict';

{
  const id = 'theme-54', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const artwork = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-bakery/' + name + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const profile = {
    'profile-assets-entry': 'purse', 'profile-recognition-entry': 'receipt', 'profile-invite-entry': 'baker-gift',
    'profile-memory-lane': 'camera', backup: 'shelf', 'profile-theme': 'palette', 'profile-app-lock': 'lock',
    'profile-privacy': 'lock', 'profile-feedback': 'study', 'profile-about': 'stand'
  };
  const scenes = {
    home: '开心果烘焙甜品车', ledger: '烘焙手账与收支明细', manual: '熊掌华夫饼键盘',
    plans: '心愿储蓄与缴费计划', settings: '我的账本与装扮', picker: '账单月份选择'
  };

  function image(name) {
    const img = document.createElement('img');
    img.src = artwork(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '开心果可颂出炉啦') {
      span.textContent = '开心果可颂出炉啦';
    }
    if (third.getAttribute('data-rail-query') !== '面包咖啡') {
      third.setAttribute('data-rail-query', '面包咖啡');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.bb54Observed === '1') return;
    liveRail.dataset.bb54Observed = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.querySelector('#home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'bb54-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML = '<span class="bb54-marquee-plaque"><b>黄油小熊 · 开心果烘焙甜品车</b></span>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年面包咖啡花多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '奶香浓郁 · 收支松软';
      }

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        const img = document.createElement('img');
        img.src = homeArt(tile.dataset.service);
        img.alt = '';
        img.draggable = false;
        const first = tile.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(img);
      }
    }

    // Keep the original SVG bounds: FluidMotion measures this element when opening the editor.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const piece = document.createElementNS(svg.namespaceURI, 'image');
      piece.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      piece.setAttribute('width', '64');
      piece.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(piece);

      if (isManual) {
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

    for (const [key, file] of Object.entries(profile)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('bb54-profile-icon'); icon.replaceChildren(image(file)); }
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
    card.className = 'theme-card bb54-card';
    card.tabIndex = 0; card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(image('stand'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '黄油小熊 · 开心果烘焙甜品车', shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/bakery.css', 'foundation/home-bakery.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[scene];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment(), stamp = image('paw');
      stamp.className = 'bb54-stamp';
      fragment.append(stamp, document.createTextNode(text));
      return fragment;
    }
  });
}
