'use strict';

{
  const id = 'theme-storybook-doors';
  const root = 'themes/' + id + '/';
  const baseId = 'theme-2';
  const base = LedgerThemes.layout(baseId);
  const art = name => root + 'assets/' + name + '.webp';
  const homeArt = name => root + 'assets/home-doors/' + name + '.webp';
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings'
  };
  const scenes = {
    home: '工坊木门与钱袋', ledger: '木门票夹账簿', manual: '工坊键盘与分类门牌',
    plans: '心愿工具台与缴费日历', settings: '我的工坊', picker: '月份轨道与账单月份'
  };
  const profileTools = {
    'profile-assets-entry': 'objects/tank', 'profile-recognition-entry': 'objects/voice',
    'profile-invite-entry': 'objects/pass', 'profile-memory-lane': 'objects/camera',
    backup: 'objects/press', 'profile-theme': 'nav-add', 'profile-app-lock': 'objects/lock',
    'profile-privacy': 'objects/lock', 'profile-feedback': 'objects/ticket',
    'profile-about': 'nav-home'
  };

  function piece(name) {
    const img = document.createElement('img');
    img.src = art(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homePiece(name) {
    const img = document.createElement('img');
    img.src = homeArt(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncDoorsRail(rail) {
    if (!rail) return;
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    if (!chip) return;
    if (chip.dataset.railQuery !== '欢笑能量') chip.dataset.railQuery = '欢笑能量';
    const span = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
    if (span && span.textContent !== '欢笑发电 · 效率翻十倍！') {
      span.textContent = '欢笑发电 · 效率翻十倍！';
    }
  }

  function observeLiveDoorsRail() {
    const bind = () => {
      if (window.LedgerThemes?.current?.() !== id) return;
      const rail = document.getElementById('hub-quick-rail');
      if (!rail) return;
      syncDoorsRail(rail);
      if (rail._sdRailObserver) return;
      const obs = new MutationObserver(() => {
        if (window.LedgerThemes?.current?.() !== id) return;
        syncDoorsRail(rail);
      });
      obs.observe(rail, { childList: true, subtree: true });
      rail._sdRailObserver = obs;
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'sd-factory-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「本月欢笑能量存满几罐」';

      syncDoorsRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) monthBudget.dataset.steadyLabel = '欢笑满格 · 电力十足';
    }

    for (const button of dom.querySelectorAll('#home .hub-service')) {
      const target = button.querySelector('.hub-icon > :first-child');
      if (target) target.replaceWith(homePiece(button.dataset.service));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the measured SVG and the original button (including the manual-sheet origin).
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(profileTools)) {
      const spot = dom.querySelector('#' + key + ' > .profile-icon');
      if (spot) { spot.classList.add('sd-profile-tool'); spot.replaceChildren(piece(name)); }
    }
    for (const screen of dom.querySelectorAll('.screen.app:not(#home)')) {
      const heading = screen.querySelector('h1');
      if (heading && !heading.closest('button')) heading.classList.add('sd-tool-heading');
    }

    observeLiveDoorsRail();
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card sd-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="sd-catalog-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(piece('nav-add'));
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, title: '童话门工坊', extended: true, shell, catalogCard,
    styles: [...base.styles, 'base-scope.css', 'workshop.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment();
      const ticket = piece('objects/ticket');
      ticket.className = 'sd-posted-ticket';
      notice.append(ticket, document.createTextNode(text));
      return notice;
    }
  });
}
