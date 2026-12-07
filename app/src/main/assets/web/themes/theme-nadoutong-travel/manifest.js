'use strict';

{
  const id = 'theme-nadoutong-travel';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const objects = root + 'assets/objects/';
  const express = root + 'assets/home-express/';
  const navIcons = {
    home: ['nav-home', 443, 316], ledger: ['nav-ledger', 314, 262],
    add: ['nav-add', 720, 368], plans: ['nav-plans', 331, 309],
    settings: ['nav-settings', 393, 269]
  };
  const tools = {
    'profile-assets-entry': 'abacus', 'profile-recognition-entry': 'camera',
    'profile-invite-entry': 'gift', 'profile-memory-lane': 'route', backup: 'dispatch',
    'profile-theme': 'cap', 'profile-app-lock': 'privacy-lock', 'profile-privacy': 'privacy-lock',
    'profile-feedback': 'widget-voice', 'profile-about': 'widget-mark'
  };
  const scenes = {
    home: '快递站与钱袋', ledger: '差旅票夹', manual: '分类票签与金额键盘',
    plans: '储蓄罐与缴费日历', settings: '工牌与个人工具', picker: '账单月份联'
  };
  const railTargets = [
    { text: '灵动胶囊自动记' },
    { text: '微信账单导入' },
    { text: '临时工出勤·全额核销！', query: '报销' }
  ];

  function picture(src, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = src;
    img.alt = '';
    img.draggable = false;
    return img;
  }
  const object = name => picture(objects + name + '.webp');
  const homePiece = (name, cls = '') => picture(express + name + '.webp', cls);

  function syncExpressRail(rail) {
    if (!rail) return;
    const labelNode = rail.querySelector('.hub-rail-label');
    if (labelNode && labelNode.textContent !== '快搜：') {
      labelNode.textContent = '快搜：';
    }
    const chips = rail.querySelectorAll('.hub-rail-chip');
    railTargets.forEach((cfg, idx) => {
      const chip = chips[idx];
      if (!chip) return;
      if (cfg.query && chip.dataset.railQuery !== cfg.query) {
        chip.dataset.railQuery = cfg.query;
      }
      const span = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('span');
      if (span && span.textContent !== cfg.text) {
        span.textContent = cfg.text;
      }
    });
  }

  function dressBudget(host) {
    const art = host.querySelector('.hub-clay-art, .hub-unconf-art');
    if (art) art.src = express + 'cockpit-hero.webp';
    const track = host.querySelector('.hub-ruler-wrap');
    if (!track || track.querySelector('.ndt-stations')) return;
    for (const figure of host.querySelectorAll('.hub-hero-figure, .hub-safe-val')) {
      figure.style.setProperty('--ndt-characters', figure.textContent.trim().length);
    }
    const stations = document.createElement('span');
    stations.className = 'ndt-stations';
    stations.setAttribute('aria-hidden', 'true');
    for (const [image, label] of [['ruler-anchor', '寄件'], ['ruler-transit', '中转'], ['ruler-delivered', '签收']]) {
      const stop = document.createElement('span');
      stop.append(homePiece(image), document.createTextNode(label));
      stations.append(stop);
    }
    track.append(stations);
    const expense = host.querySelector('.hub-story-row b');
    if (expense && /^¥[\d,]+$/.test(expense.textContent)) expense.append('.00');
  }

  function observeLiveHome() {
    const bind = () => {
      const rail = document.getElementById('hub-quick-rail');
      if (!rail || rail._ndtRailObserver) return;
      syncExpressRail(rail);
      const obs = new MutationObserver(() => syncExpressRail(rail));
      obs.observe(rail, { childList: true, subtree: true });
      rail._ndtRailObserver = obs;
      // The controller replaces the budget button on refresh. Only dress its new children.
      const budget = document.getElementById('hub-month-budget');
      dressBudget(budget);
      new MutationObserver(() => dressBudget(budget)).observe(budget, { childList: true });
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.getElementById('home');

    if (home) {
      const bg = homePiece('scene-header', 'ndt-depot-header');
      bg.alt = '一人之下·哪都通快递 差旅报销单';
      bg.width = 2170;
      bg.height = 725;
      bg.fetchPriority = 'high';
      home.prepend(bg);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「这趟出差能找公司报多少」';
      }

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '票据齐全·火速到账';
      }

      syncExpressRail(home.querySelector('#hub-quick-rail'));

      const slip = document.createElement('div');
      slip.className = 'ndt-dispatch';
      const motto = document.createElement('span');
      motto.className = 'ndt-dispatch-copy';
      motto.textContent = '华北大区月底差旅垫付待回款 · 贴好每一张发票一分钱都不垫亏';
      motto.setAttribute('aria-hidden', 'true');
      slip.append(home.querySelector('#hub-crown-more'), motto);
      home.querySelector('#hub-feed').before(slip);
    }

    // Only replace the illustration: the service button and its live badge remain controller-owned.
    for (const button of dom.querySelectorAll('#home .hub-service[data-service]')) {
      button.querySelector('.hub-icon').firstElementChild.replaceWith(homePiece(button.dataset.service));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const [file, width, height] = navIcons[isManual ? 'add' : button.dataset.tab];
      const piece = document.createElementNS(svg.namespaceURI, 'image');
      piece.setAttribute('href', express + file + '.webp');
      piece.setAttribute('width', width);
      piece.setAttribute('height', height);
      svg.setAttribute('viewBox', `0 0 ${width} ${height}`);
      svg.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      // FluidMotion measures this SVG as the origin of the manual-entry sheet.
      svg.replaceChildren(piece);

      let label = button.querySelector('.nav-face > span');
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!label) {
          label = document.createElement('span');
          svg.after(label);
        }
        label.textContent = '记一笔';
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (label) label.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(tools)) {
      const slot = dom.getElementById(key).querySelector('.profile-icon');
      slot.classList.add('ndt-piece');
      slot.replaceChildren(object(name));
    }
    const haptics = dom.querySelector('.profile-haptics-row .profile-icon');
    haptics.classList.add('ndt-piece');
    haptics.replaceChildren(object('widget-voice'));
    dom.getElementById('t2-sticker-title').textContent = '分类票签';
    dom.getElementById('t2-sticker-shelf').setAttribute('aria-label', '分类票签');
    dom.getElementById('t2-rp-change').textContent = '换票签 ›';
    dom.querySelector('.manual-hero-swap-chip').textContent = '换票签 ›';
    dom.querySelector('.manual-hero-sub').firstChild.nodeValue = '本笔票签：';
    const skinBar = dom.getElementById('t2-widget-skin-bar');
    if (skinBar) skinBar.setAttribute('aria-label', '桌面小组件外观');

    observeLiveHome();
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card ndt-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="ndt-catalog-copy"><strong data-theme-title></strong><span>' +
      '<b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    const van = object('widget-mark');
    van.loading = 'lazy';
    card.append(van);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '哪都通差旅报销', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/dispatch.css', 'pages.css', 'home-express.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[scene];
    },
    postedNotice(text) {
      const mark = object('seal');
      mark.className = 'ndt-postmark';
      const result = document.createDocumentFragment();
      result.append(mark, document.createTextNode(text));
      return result;
    }
  });
}
