'use strict';

{
  const id = 'theme-24', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-manor/' + name + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const captions = {home:'淘淘乐街的钱袋中枢', ledger:'SMC 收支手帐', manual:'选分类，用金豆键盘记一笔',
    picker:'按月翻阅手帐', plans:'缴费日历和心愿储蓄', settings:'我的账本与装扮'};

  function sticker(name) {
    const img = document.createElement('img');
    img.src = object(name);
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
    if (span && span.textContent !== '超级精灵守护钱包') {
      span.textContent = '超级精灵守护钱包';
    }
    if (third.getAttribute('data-rail-query') !== '金豆') {
      third.setAttribute('data-rail-query', '金豆');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.m24Observed === '1') return;
    liveRail.dataset.m24Observed = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    const home = tree.querySelector('#home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'm24-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML =
        '<span class="m24-street-sign">淘淘乐街</span>' +
        '<span class="m24-marquee-scroll"><b>摩尔庄园 · 淘淘乐街与摩尔豆银行</b></span>' +
        '<span class="m24-bank-sign">摩尔豆银行</span>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「本月攒了多少金豆」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '金豆满仓 · 庄园富足';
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

    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this SVG as the origin for the manual-entry transition.
      const svg = tab.querySelector('.nav-face > svg') || tab.querySelector('svg');
      if (!svg) continue;
      const isManual = tab.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[tab.dataset.tab]));
      svg.replaceChildren(image);

      if (isManual) {
        tab.setAttribute('aria-label', '记一笔');
        if (!tab.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (tab.dataset.tab === 'ledger') {
        tab.setAttribute('aria-label', '明细');
        const span = tab.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
      }
    }

    const tools = {'profile-recognition-entry':'reimburse', 'profile-invite-entry':'gift', 'profile-memory-lane':'journal',
      backup:'budget', 'profile-theme':'gear', 'profile-app-lock':'credit', 'profile-privacy':'banker',
      'profile-feedback':'letter', 'profile-about':'mole'};
    for (const [key, prop] of Object.entries(tools)) {
      const well = tree.querySelector('#' + key + ' > .profile-icon');
      if (well) { well.classList.add('m24-profile-prop'); well.replaceChildren(sticker(prop)); }
    }
    tree.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="mole_bean_bank" aria-pressed="false"><i class="t2-w-skin-dot m24-swatch" aria-hidden="true"></i><span>摩尔豆银行</span><em class="t2-w-skin-vip">VIP</em></button>');

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card m24-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="m24-catalog-copy"><small>摩尔庄园</small><strong data-theme-title></strong><div><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(sticker('chef'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended:true, title:'淘淘乐街与摩尔豆银行', shell, catalogCard,
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/manor.css', 'foundation/home-manor.css'],
    preview:Object.fromEntries(Object.keys(captions).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = captions[key];
    },
  });
}
