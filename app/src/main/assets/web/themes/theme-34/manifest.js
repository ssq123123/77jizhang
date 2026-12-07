'use strict';

{
  const id = 'theme-34';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = name => root + 'assets/home-juxialou/' + name;
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const scenes = {
    home: '菊下楼的钱袋与待办',
    ledger: '青花账簿明细',
    manual: '菜品分类与瓷面键盘',
    plans: '心愿与缴费计划',
    settings: '我的账房与装扮',
    picker: '选择账单月份',
  };

  function prop(key, folder = 'objects') {
    const img = document.createElement('img');
    img.src = folder === 'home' ? homeArt(key + '.webp') : object(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const label = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('span');
    if (label && label.textContent !== '发光料理级省钱') {
      label.textContent = '发光料理级省钱';
    }
    if (third.getAttribute('data-rail-query') !== '今年大餐美食花了多少') {
      third.setAttribute('data-rail-query', '今年大餐美食花了多少');
    }
  }

  function observeQuickRail() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    syncQuickRail(rail);
    if (!rail.dataset.jxObserved) {
      rail.dataset.jxObserved = '1';
      new MutationObserver(() => syncQuickRail(rail)).observe(rail, { childList: true });
    }
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    const home = tree.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'jx-banquet-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「今年大餐美食多少」';

      const rail = home.querySelector('#hub-quick-rail');
      syncQuickRail(rail);

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) monthBudget.dataset.steadyLabel = '火候与节奏极稳';

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        // Only replace the decoration; preserve live sibling #hub-reimburse-count.
        const first = tile.querySelector('.hub-icon > :first-child');
        if (first) first.replaceWith(prop(tile.dataset.service, 'home'));
      }
    }

    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[button.dataset.tab]));
      svg.replaceChildren(image); // Keep the SVG measured by the manual-entry transition.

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

    const profile = {
      'profile-recognition-entry': 'reimburse',
      'profile-invite-entry': 'gift',
      'profile-memory-lane': 'planner',
      backup: 'books',
      'profile-theme': 'gear',
      'profile-app-lock': 'credit',
      'profile-privacy': 'wishes',
      'profile-feedback': 'chef',
      'profile-about': 'home',
    };
    for (const [key, art] of Object.entries(profile)) {
      const icon = tree.querySelector('#' + key + ' > .profile-icon');
      if (icon) {
        icon.classList.add('jx-tool');
        icon.replaceChildren(prop(art, 'objects'));
      }
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', observeQuickRail, { once: true });
    }
    queueMicrotask(observeQuickRail);
    setTimeout(observeQuickRail, 0);

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card jx-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="jx-card-copy"><small>中华小当家</small><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(prop('hero', 'objects'));
    return card;
  }

  function postedNotice(text) {
    const content = document.createDocumentFragment();
    const seal = document.createElement('i');
    seal.className = 'jx-posted-seal';
    seal.setAttribute('aria-hidden', 'true');
    seal.textContent = '记';
    content.append(seal, document.createTextNode(text));
    return content;
  }

  LedgerThemes.register({
    ...layout,
    id,
    root,
    extended: true,
    title: '菊下楼特级发光账本',
    shell,
    catalogCard,
    postedNotice,
    styles: [
      ...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')),
      'foundation/controls.css',
      'foundation/porcelain.css',
      'foundation/home-juxialou.css',
    ],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
  });
}
