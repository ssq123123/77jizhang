'use strict';

{
  const id = 'theme-52';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-shohoku/' + name;
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'whistle', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'camera', backup: 'books', 'profile-theme': 'gear', 'profile-app-lock': 'budget',
    'profile-privacy': 'credit', 'profile-feedback': 'reimburse', 'profile-about': 'crossing'
  };
  const scenes = {
    home: '镰仓道口与社团队账', ledger: '湘北队务账簿', picker: '账簿月份选择',
    manual: '记一笔与计分器键盘', plans: '球队日程与心愿储蓄', settings: '我的社团与装扮'
  };

  function picture(key, fromHome = false) {
    const img = document.createElement('img');
    img.src = fromHome ? homeArt(key + '.webp') : art(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const labelSpan = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (labelSpan && labelSpan.textContent !== '30日元买战靴') {
      labelSpan.textContent = '30日元买战靴';
    }
    if (third.dataset.railQuery !== '球鞋运动') {
      third.dataset.railQuery = '球鞋运动';
    }
    if (third.hasAttribute('data-service')) {
      third.removeAttribute('data-service');
    }
  }

  let railObserver = null;
  function attachRailObserver() {
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    if (document.documentElement.dataset.ledgerTheme === id) {
      patchQuickRail(rail);
    }
    if (railObserver) railObserver.disconnect();
    railObserver = new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(rail);
      }
    });
    railObserver.observe(rail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const crossingHeader = document.createElement('div');
      crossingHeader.className = 'sh52-crossing-header';
      crossingHeader.setAttribute('aria-hidden', 'true');
      home.prepend(crossingHeader);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年球鞋运动花多少」';

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) monthBudget.dataset.steadyLabel = '掌控篮板与预算';

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        const iconFirst = tile.querySelector('.hub-icon > :first-child');
        if (iconFirst) iconFirst.replaceWith(picture(tile.dataset.service, true));
      }
    }

    // Retain the SVG that FluidMotion measures, and ensure all 5 dock labels are visible.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const img = document.createElementNS(svg.namespaceURI, 'image');
      img.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[button.dataset.tab]));
      img.setAttribute('width', '64');
      img.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(img);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!svg.nextElementSibling) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, value] of Object.entries(profile)) {
      const well = dom.querySelector('#' + key + ' > .profile-icon');
      if (well) { well.classList.add('sh52-profile-art'); well.replaceChildren(picture(value, false)); }
    }

    queueMicrotask(attachRailObserver);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', attachRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card sh52-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="sh52-card-copy"><strong data-theme-title></strong><small>一旦放弃预算，月底就提前结束了哦。</small><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(picture('gear', false));
    return card;
  }

  function postedNotice(text) {
    const notice = document.createDocumentFragment();
    const mark = picture('roster', false);
    mark.className = 'sh52-notice-mark';
    notice.append(mark, document.createTextNode(text));
    return notice;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, shell, catalogCard, postedNotice,
    title: '镰仓高校前路口与30日元战靴',
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/shohoku.css', 'foundation/home-shohoku.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(s => [s, root + 'previews/' + s + '.webp'])),
    previewScene(s) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[s];
    }
  });
}
