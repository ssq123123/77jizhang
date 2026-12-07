'use strict';

{
  const id = 'theme-gummy-airship';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = key => root + 'assets/home-arena/' + key + '.webp';
  const scenes = {
    home: '潜艇擂台与月度软糖钱袋', ledger: '飞行日志与收支明细', manual: '橡胶挂件与记账键盘',
    plans: '心愿储蓄与缴费计划', settings: '伙伴行囊与设置', picker: '飞行月历'
  };
  const navIcons = {
    home: ['nav-home', 640, 409],
    ledger: ['nav-ledger', 408, 358],
    manual: ['nav-add', 358, 419],
    plans: ['nav-plans', 419, 363],
    settings: ['nav-settings', 442, 392]
  };
  const navLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的'
  };
  const pockets = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'lens', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'camera', backup: 'books', 'profile-theme': 'balloon',
    'profile-app-lock': 'privacy-lock', 'profile-privacy': 'privacy-lock', 'profile-feedback': 'mail', 'profile-about': 'goose'
  };
  const cabins = {
    log: 'ledger ledger-books bill-search stats expense-category trend monthly-review annual-bill',
    dispatch: 'plans payment-plans payment-editor cashflow-calendar installments credit-cycles',
    locker: 'assets asset-checkup asset-review-editor account-add budget-center',
    wishes: 'goal-editor goal-detail wish-archive wish-savings active-hub pending-hub milestones',
    gym: 'social-ledger gear-studio cooling-pool shared-aa reimbursements',
    radio: 'manual import screenshot-review smart-entry global-search recognition-settings',
    cabin: 'settings account-profile themes theme-preview vip-benefits vip-plans invite-hub memory-gallery',
    safe: 'privacy-lock data-privacy backup-center about-app about-updates about-licenses-page help-feedback support-ticket-detail'
  };

  function toy(key, className) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = art(key);
    if (className) img.className = className;
    return img;
  }

  function homeToy(key, className) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = homeArt(key);
    if (className) img.className = className;
    return img;
  }

  function syncArenaRail(rail) {
    const chip = rail.querySelectorAll('.hub-rail-chip')[2];
    chip.dataset.railQuery = '软糖币';
    chip.querySelector('.hub-rail-face > span').textContent = '擂台冠军·软糖满仓！';
  }

  class GummyAirshipPurse extends HTMLElement {
    connectedCallback() {
      const rail = this.closest('#home').querySelector('#hub-quick-rail');
      this.observer = new MutationObserver(records => {
        for (const record of records) {
          if (record.target === rail) syncArenaRail(rail);
          else this.syncGummyLane();
        }
      });
      // The shared controller replaces the children of these two hosts on refresh.
      this.observer.observe(rail, { childList: true });
      this.observer.observe(this, { childList: true });
      this.syncGummyLane();
      syncArenaRail(rail);
    }
    disconnectedCallback() {
      if (this.observer) this.observer.disconnect();
    }
    syncGummyLane() {
      const figure = this.querySelector('.hub-clay-art, .hub-unconf-art');
      if (figure) figure.src = homeArt('cockpit-hero');
      const lane = this.querySelector('.hub-ruler-track');
      if (!lane) return; // No ruler in the unset-budget or error state.
      const day = parseFloat(lane.querySelector('.toy25-calendar-fill').style.width);
      const spent = parseFloat(lane.querySelector('.hub-ruler-burn').style.width);
      const lit = Math.floor(14 * Math.max(day, spent) / 100);
      lane.style.setProperty('--ga-lit', (100 * lit / 14) + '%');
      const story = this.querySelector('.hub-story-row');
      const paid = story.querySelector('b');
      if (!paid.textContent.includes('.')) paid.append('.00');
      story.classList.toggle('ga-wide-story', story.textContent.length > 37);
    }
  }

  if (!customElements.get('gummy-airship-purse')) {
    customElements.define('gummy-airship-purse', GummyAirshipPurse);
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const dom = tpl.content;
    for (const [cabin, names] of Object.entries(cabins)) {
      for (const el of dom.querySelectorAll(names.split(' ').map(key => '#' + key).join(','))) {
        el.dataset.gaCabin = cabin;
      }
    }

    const home = dom.querySelector('#home');
    if (home) {
      const header = document.createElement('div');
      header.className = 'ga-arena-header';
      header.setAttribute('aria-hidden', 'true');
      const sky = homeToy('scene-header', 'ga-arena-sky');
      sky.fetchPriority = 'high';
      sky.width = 2172;
      sky.height = 391;
      header.append(sky);
      const searchZone = home.querySelector('.hub-search-zone');
      if (searchZone) searchZone.before(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「本赛季攒了多少软糖币」';

      syncArenaRail(home.querySelector('#hub-quick-rail'));
      const motto = document.createElement('p');
      motto.className = 'ga-motto';
      motto.textContent = '限定皇家骑士皮肤软糖币储蓄 · 擂台上重拳出击花钱上稳如泰山';
      home.querySelector('.hub-sticky-head').after(motto);
      const actions = home.querySelector('#hub-crown-actions');
      actions.prepend(home.querySelector('#hub-live-pill'));
      home.querySelector('#hub-feed').after(actions);
    }

    for (const btn of dom.querySelectorAll('#home .hub-service')) {
      // The reimbursement badge is a sibling of the art; the controller owns its count.
      btn.querySelector('.hub-icon').firstElementChild.replaceWith(homeToy(btn.dataset.service));
    }

    const budgetHost = dom.getElementById('hub-month-budget');
    if (budgetHost) {
      const purse = document.createElement('gummy-airship-purse');
      purse.id = budgetHost.id;
      purse.className = budgetHost.className;
      purse.dataset.steadyLabel = '呆萌稳囊·软糖富翁';
      budgetHost.replaceWith(purse);
    }

    for (const btn of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this SVG when the manual editor opens.
      const svg = btn.querySelector('.nav-face > svg');
      const stamp = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = btn.id === 'manual-add';
      const [icon, w, h] = navIcons[isManual ? 'manual' : btn.dataset.tab];
      svg.setAttribute('viewBox', '0 0 ' + w + ' ' + h);
      svg.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      stamp.setAttribute('width', w);
      stamp.setAttribute('height', h);
      stamp.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      stamp.setAttribute('href', homeArt(icon));
      svg.replaceChildren(stamp);
      if (isManual) {
        btn.setAttribute('aria-label', '记一笔');
        if (!btn.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else {
        const text = navLabels[btn.dataset.tab];
        if (text) {
          btn.setAttribute('aria-label', text);
          if (svg.nextElementSibling) svg.nextElementSibling.textContent = text;
        }
      }
    }

    for (const [entry, key] of Object.entries(pockets)) {
      dom.querySelector('#' + entry + ' > .profile-icon').replaceWith(toy(key, 'profile-icon ga-tool'));
    }
    const haptics = dom.querySelector('.profile-haptics-row > .profile-icon');
    const phone = document.createElement('img');
    phone.className = 'profile-icon ga-tool';
    phone.alt = '';
    phone.src = assets + 'category-icons/phone.png';
    haptics.replaceWith(phone);
    dom.querySelector('.manual-hero-swap-chip').textContent = '换挂件 ›';
    dom.querySelector('.manual-hero-sub').firstChild.nodeValue = '本笔挂件：';
    dom.querySelector('#t2-sticker-title').textContent = '分类挂件';
    dom.querySelector('#t2-rp-change').textContent = '换挂件 ›';
    return tpl.innerHTML;
  }

  function catalogCard() {
    const el = document.createElement('article');
    el.className = 'theme-card ga-catalog';
    el.setAttribute('role', 'button');
    el.tabIndex = 0;
    el.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    el.append(toy('crew'));
    return el;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '尼莫软糖币擂台', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'materials.css', 'cabins.css', 'controls.css', 'home-arena.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
      const material = document.getElementById('t2-dock-sub');
      if (material) material.textContent = '短绒伙伴 · 软糖币 · 潜艇擂台';
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      fragment.append(toy('receipt', 'ga-posted'), document.createTextNode(text));
      return fragment;
    }
  });
}
