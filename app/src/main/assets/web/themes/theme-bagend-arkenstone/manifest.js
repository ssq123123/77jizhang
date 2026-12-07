'use strict';

{
  const id = 'theme-bagend-arkenstone', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '夏尔绿门与钱袋中枢', ledger: '红皮书收支明细', manual: '羽笔记账与黄铜键盘',
    plans: '旅行计划与心愿罐', settings: '袋底洞个人手册', picker: '羊皮纸月份索引'
  };
  const profile = {
    '#profile-assets-entry': 'objects/chest', '#profile-recognition-entry': 'objects/lamp',
    '#profile-invite-entry': 'entries/gift', '#profile-memory-lane': 'objects/camera',
    '#backup': 'objects/letters', '#profile-theme': 'objects/leaf',
    '.profile-haptics-row': 'objects/horn', '#profile-app-lock': 'objects/privacy-lock',
    '#profile-privacy': 'objects/privacy-lock', '#profile-feedback': 'objects/quill', '#profile-about': 'objects/door'
  };
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const url = part => root + 'assets/' + part + '.webp';
  const homeArt = part => root + 'assets/home-shire/' + part + '.webp';

  function art(part) {
    const img = document.createElement('img'); img.alt = ''; img.draggable = false;
    img.src = url(part); return img;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '孤山秘宝契约分红') {
      span.textContent = '孤山秘宝契约分红';
    }
    if (third.getAttribute('data-rail-query') !== '第二顿早餐') {
      third.setAttribute('data-rail-query', '第二顿早餐');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.shireObserved === '1') return;
    liveRail.dataset.shireObserved = '1';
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
    const home = dom.getElementById('home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'be-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年第二顿早餐花多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '袋底洞富足 · 秘宝生辉';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        const img = document.createElement('img');
        img.alt = '';
        img.draggable = false;
        img.src = homeArt(button.dataset.service);
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(img);
      }
    }

    for (const [selector, piece] of Object.entries(profile)) {
      const slot = dom.querySelector(selector + ' > .profile-icon');
      if (slot) {
        slot.classList.add('be-illustration');
        slot.replaceChildren(art(piece));
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures .nav-face > svg on all nav items; preserve SVG wrapper on every button.
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const ns = svg.namespaceURI;
      const image = document.createElementNS(ns, 'image');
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

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.tabIndex = 0; card.setAttribute('role','button'); card.className = 'theme-card be-catalog';
    card.innerHTML = '<div class="be-card-copy"><strong data-theme-title></strong><span><b hidden data-theme-current>当前使用中</b><b hidden data-theme-vip>VIP 专属</b><b hidden data-theme-available>可用</b></span></div>';
    const chest = art('objects/chest'); chest.loading = 'lazy'; card.append(chest);
    return card;
  }

  LedgerThemes.register({...layout, id, root, extended:true, title:'夏尔绿门小屋与孤山阿肯宝石', shell, catalogCard,
    styles:[...layout.styles,'layout.css','folio.css','hearth.css','surfaces.css','home-shire.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(key=>[key, root+'previews/'+key+'.webp'])),
    previewScene(key) {
      const desc = document.getElementById('t2-scene-desc'); if (desc) desc.textContent = scenes[key];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment(), seal = art('objects/seal');
      seal.className='be-stamp'; notice.append(seal,document.createTextNode(text)); return notice;
    }
  });
}
