'use strict';

{
  const id = 'theme-attic-tandem-savings';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-attic/' + name + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const scenes = {home: '阳光阁楼与钱袋', ledger: '线装账簿', manual: '木作记账台',
    plans: '心愿存钱猪与缴费日历', settings: '我的工坊', picker: '活页月份签'};
  const settingsArt = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'workbench', 'profile-invite-entry': 'gift',
    'profile-memory-lane': 'gear', backup: 'journal', 'profile-theme': 'attic',
    'profile-app-lock': 'privacy-lock', 'profile-privacy': 'sealed', 'profile-feedback': 'posted',
    'profile-about': 'attic'
  };

  function picture(name) {
    const el = document.createElement('img');
    el.src = object(name);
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
    if (span && span.textContent !== '同心协力存钱挑战') {
      span.textContent = '同心协力存钱挑战';
    }
    if (third.getAttribute('data-rail-query') !== '双人合账') {
      third.setAttribute('data-rail-query', '双人合账');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.atticObserved === '1') return;
    liveRail.dataset.atticObserved = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.getElementById('home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'attic-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「双人合账共同开销多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '默契满分 · 合账极稳';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        // The live reimbursement count shares this slot with the illustration.
        const img = document.createElement('img');
        img.src = homeArt(button.dataset.service);
        img.alt = '';
        img.draggable = false;
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(img);
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures this existing SVG as the origin of the real manual sheet.
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const ns = svg.namespaceURI;
      const img = document.createElementNS(ns, 'image');
      img.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      img.setAttribute('width', '64');
      img.setAttribute('height', '64');

      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(img);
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

    for (const [field, name] of Object.entries(settingsArt)) {
      const slot = dom.getElementById(field)?.querySelector('.profile-icon');
      if (slot) { slot.classList.add('attic-piece'); slot.replaceChildren(picture(name)); }
    }
    const haptics = dom.querySelector('.profile-haptics-row .profile-icon');
    if (haptics) { haptics.classList.add('attic-piece'); haptics.replaceChildren(picture('iou')); }
    dom.getElementById('t2-sticker-title').textContent = '分类木牌';
    dom.getElementById('t2-rp-change').textContent = '换木牌 ›';

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card attic-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="attic-swatch"></div><div class="attic-catalog-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    return card;
  }

  LedgerThemes.register({...layout, id, root, title: '阁楼合账工坊', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'structure.css', 'workshop.css', 'home.css', 'home-attic.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
    postedNotice(text) {
      const fragment = document.createDocumentFragment();
      const receipt = picture('posted');
      receipt.className = 'attic-posted';
      fragment.append(receipt, document.createTextNode(text));
      return fragment;
    }
  });
}
