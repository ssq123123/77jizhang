'use strict';

{
  const id = 'theme-50';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-pixiu/' + name + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'receipt', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'camera', backup: 'books', 'profile-theme': 'pixiu', 'profile-app-lock': 'lock',
    'profile-privacy': 'lock', 'profile-feedback': 'reimburse', 'profile-about': 'station'
  };
  const scenes = {
    home: '只进不出暴富局与月度财库', ledger: '收支明细', manual: '记一笔与玉石键盘',
    plans: '心愿与缴费计划', settings: '我的账本与装扮', picker: '账单月份选择'
  };

  function figure(name) {
    const image = document.createElement('img');
    image.src = art(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '瑞兽镇库·财气拉满') {
      span.textContent = '瑞兽镇库·财气拉满';
    }
    if (third.getAttribute('data-rail-query') !== '只进不出攒钱') {
      third.setAttribute('data-rail-query', '只进不出攒钱');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.px50Observed === '1') return;
    liveRail.dataset.px50Observed = '1';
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
      scenic.className = 'px50-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML = '<span class="px50-marquee-plaque"><b>只进不出</b></span>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「本月只进不出攒多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '只进不出 · 财库稳固';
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

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this SVG, including the manual-entry animation origin.
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(image);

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

    for (const [key, name] of Object.entries(profile)) {
      const icon = dom.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('px50-profile-piece'); icon.replaceChildren(figure(name)); }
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
    card.className = 'theme-card px50-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="px50-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('pixiu'));
    return card;
  }

  function postedNotice(text) {
    const fragment = document.createDocumentFragment();
    const mark = figure('receipt');
    mark.className = 'px50-receipt-mark';
    fragment.append(mark, document.createTextNode(text));
    return fragment;
  }

  LedgerThemes.register({
    ...layout, id, root, shell, extended: true, title: '小貔貅只进不出暴富局', catalogCard, postedNotice,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/jade-city.css', 'foundation/home-pixiu.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(s => [s, root + 'previews/' + s + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    }
  });
}
