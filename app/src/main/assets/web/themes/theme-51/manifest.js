'use strict';

{
  const id = 'theme-51';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const prop = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-talisman/' + name + '.webp';
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings',
  };
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'reimburse', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'camera', backup: 'books', 'profile-theme': 'budget', 'profile-app-lock': 'lock',
    'profile-privacy': 'lock', 'profile-feedback': 'subscriptions', 'profile-about': 'store'
  };
  const scenes = {
    home: '古董店的钱袋与待办',
    ledger: '古董账簿',
    manual: '记一笔与玉石键盘',
    plans: '心愿与缴费',
    settings: '我的古董店',
    picker: '账单月份选择',
  };

  function figure(name, srcFn = prop) {
    const el = document.createElement('img');
    el.src = srcFn(name);
    el.alt = '';
    el.draggable = false;
    return el;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '还有一件事·记账') {
      span.textContent = '还有一件事·记账';
    }
    if (third.getAttribute('data-rail-query') !== '还有一件事：咖啡花多少') {
      third.setAttribute('data-rail-query', '还有一件事：咖啡花多少');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.uv51Observed === '1') return;
    liveRail.dataset.uv51Observed = '1';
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
      const counterHeader = document.createElement('div');
      counterHeader.className = 'uv51-counter-header';
      counterHeader.setAttribute('aria-hidden', 'true');
      home.prepend(counterHeader);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「还有一件事：咖啡花多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '符咒镇守 · 只进不出';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        const first = button.querySelector('.hub-icon > :first-child');
        if (first) {
          first.replaceWith(figure(button.dataset.service, homeArt));
        }
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the measured SVG and the original button for FluidMotion and the manual-entry origin.
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const art = document.createElementNS(svg.namespaceURI, 'image');
      art.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      art.setAttribute('width', '64');
      art.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(art);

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

    for (const [entryId, name] of Object.entries(profile)) {
      const well = dom.querySelector('#' + entryId + ' > .profile-icon');
      if (well) {
        well.classList.add('uv51-piece');
        well.replaceChildren(figure(name, prop));
      }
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
    card.className = 'theme-card uv51-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="uv51-card-label"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('budget', homeArt));
    return card;
  }

  LedgerThemes.register({
    ...layout,
    id,
    root,
    shell,
    extended: true,
    title: '老爹古董店与十二符咒金库',
    catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/antique-shop.css', 'foundation/home-talisman.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[key];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const mark = figure('reimburse', prop);
      mark.className = 'uv51-stamped';
      fragment.append(mark, document.createTextNode(text));
      return fragment;
    }
  });
}
