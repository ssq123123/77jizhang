'use strict';

{
  const id = 'theme-finishline-crown';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const prop = key => root + 'assets/objects/' + key + '.webp';
  const homeProp = key => root + 'assets/home-hd/' + key + '.webp';
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings',
  };
  const scenes = {
    home: '皇冠拱门与本月钱袋', ledger: '终点记事簿', manual: '记一笔与软胶踏键',
    plans: '心愿与缴费计划', settings: '我的与装扮', picker: '账单月份选择'
  };
  const stations = {
    journal: 'ledger ledger-books bill-search reimbursements shared-aa social-ledger',
    timing: 'stats trend expense-category monthly-review annual-bill installments credit-cycles cashflow-calendar',
    entry: 'manual import screenshot-review smart-entry recognition-settings',
    steps: 'plans goal-editor goal-detail wish-archive payment-editor wish-savings payment-plans milestones budget-center',
    lockers: 'assets asset-checkup account-add asset-review-editor gear-studio cooling-pool',
    podium: 'settings account-profile vip-benefits vip-plans themes theme-preview invite-hub memory-gallery',
    gate: 'privacy-lock data-privacy backup-center about-app about-updates about-licenses-page help-feedback support-ticket-detail global-search active-hub pending-hub'
  };
  const profile = {
    'profile-assets-entry':'vault', 'profile-recognition-entry':'review', 'profile-invite-entry':'gift',
    'profile-memory-lane':'books', backup:'budget', 'profile-theme':'podium', 'profile-app-lock':'privacy-lock',
    'profile-privacy':'privacy-lock', 'profile-feedback':'reimburse', 'profile-about':'gate'
  };

  function model(name) {
    const img = document.createElement('img');
    img.src = prop(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeModel(name) {
    const img = document.createElement('img');
    img.src = homeProp(name);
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
    if (span && span.textContent !== 'QUALIFIED · 稳稳晋级！') {
      span.textContent = 'QUALIFIED · 稳稳晋级！';
    }
    if (third.getAttribute('data-rail-query') !== '月底闯关能拿金皇冠吗') {
      third.setAttribute('data-rail-query', '月底闯关能拿金皇冠吗');
    }
  }

  function bindQuickRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current?.() !== id) return;
    if (document.documentElement.dataset.ledgerTheme && document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.fc08Observed === '1') return;
    liveRail.dataset.fc08Observed = '1';
    new MutationObserver(() => {
      if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current?.() === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content, hero = document.createElement('img');
    const home = dom.getElementById('home');
    hero.className = 'finishline-arch';
    hero.src = assets + 'home-hd/header-scene.webp';
    hero.alt = '';
    hero.draggable = false;
    hero.fetchPriority = 'high';
    home.prepend(hero);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「月底闯关能拿金皇冠吗」';

    patchQuickRail(home.querySelector('#hub-quick-rail'));

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '成功晋级 · 稳夺皇冠';

    for (const tile of dom.querySelectorAll('#home .hub-service')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(homeModel(tile.dataset.service));
    }
    // Keep the measured SVG box intact: FluidMotion uses it as the manual sheet's transition origin.
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const icon = document.createElementNS(svg.namespaceURI, 'image');
      icon.setAttribute('href', homeProp(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      icon.setAttribute('width', '80');
      icon.setAttribute('height', '80');
      svg.setAttribute('viewBox', '0 0 80 80');
      svg.replaceChildren(icon);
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
    for (const [station, ids] of Object.entries(stations)) {
      for (const key of ids.split(' ')) dom.getElementById(key).dataset.finishlineStation = station;
    }
    for (const [key, name] of Object.entries(profile)) {
      const slot = dom.getElementById(key).querySelector('.profile-icon');
      slot.classList.add('finishline-small-prop');
      slot.replaceChildren(model(name));
    }
    for (const [preset, key] of Object.entries({rent:'rent', utilities:'water-bill', phone:'phone', internet:'internet', subscription:'subscription'})) {
      const img = document.createElement('img');
      img.src = assets + 'category-icons/' + key + '.png';
      img.alt = '';
      dom.querySelector(`#plans .plan-presets button[onclick*="'${preset}'"] span`).replaceChildren(img);
    }
    dom.getElementById('t2-sticker-title').textContent = '分类软胶徽章';
    dom.getElementById('t2-rp-change').textContent = '换图标 ›';
    dom.getElementById('t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.className = 'theme-card finishline-catalog';
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    const mascot = model('purse');
    mascot.loading = 'lazy';
    card.append(mascot);
    return card;
  }

  LedgerThemes.register({...layout, id, root, shell, catalogCard, extended: true, title: '终点金皇冠',
    styles: [...layout.styles, 'layout.css', 'park.css', 'home.css', 'stations.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const notice = document.createDocumentFragment(), receipt = model('reimburse');
      receipt.className = 'finishline-posted';
      notice.append(receipt, document.createTextNode(text));
      return notice;
    }
  });
}
