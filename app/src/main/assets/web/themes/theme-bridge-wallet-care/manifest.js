'use strict';

{
  const id = 'theme-bridge-wallet-care';
  const title = '桥畔钱包护理站';
  const pack = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => pack + 'assets/' + name + '.webp';
  const hdArt = name => pack + 'assets/home-hd/' + name;
  const primaryServices = new Set(['books', 'aa', 'reimburse', 'budget']);
  const navIcons = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const navLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的',
  };
  const scenes = {home: '桥畔钱包与待办', ledger: '桥畔收支账簿', manual: '记一笔与金额键盘',
    plans: '心愿与缴费计划', settings: '我的护理站', picker: '账单月份选择'};
  const profile = {'profile-assets-entry': 'objects/safe', 'profile-recognition-entry': 'objects/scanner',
    'profile-invite-entry': 'gift', 'profile-memory-lane': 'gear', backup: 'objects/backup-box',
    'profile-theme': 'objects/bloom', 'profile-app-lock': 'objects/privacy-lock', 'profile-privacy': 'objects/privacy-lock',
    'profile-feedback': 'task-slip', 'profile-about': 'dock-home'};

  function figure(name) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = art(name);
    return img;
  }

  function hdFigure(name) {
    const img = document.createElement('img');
    img.alt = '';
    img.draggable = false;
    img.src = hdArt(name + '.webp');
    return img;
  }

  function syncQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    if (labelSpan && labelSpan.textContent !== '1至10级消费健康扫描') {
      labelSpan.textContent = '1至10级消费健康扫描';
    }
    if (third.hasAttribute('data-rail-query') && third.getAttribute('data-rail-query') !== '消费健康') {
      third.setAttribute('data-rail-query', '消费健康');
    }
  }

  function suppressDevSseDisconnectToast() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    const bar = document.getElementById('ledger-dev-error');
    if (bar && bar.textContent && bar.textContent.includes('页面连接中断')) {
      bar.hidden = true;
    }
  }

  function syncCockpitPinTag(budgetEl) {
    if (!budgetEl) return;
    const tag = budgetEl.querySelector('.hub-pin-tag');
    if (!tag || tag.querySelector('b')) return;
    const m = (tag.textContent || '').match(/^(今日\s*)(\d+%)$/);
    if (m) {
      const b = document.createElement('b');
      b.textContent = m[2];
      tag.replaceChildren(document.createTextNode('今日 '), b);
    }
  }

  function bindQuickRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    suppressDevSseDisconnectToast();
    if (document.body && document.body.dataset.bwcDevGuard !== '1') {
      document.body.dataset.bwcDevGuard = '1';
      new MutationObserver(() => {
        if (LedgerThemes.current() !== id) return;
        suppressDevSseDisconnectToast();
      }).observe(document.body, { childList: true });
    }
    const budgetEl = document.getElementById('hub-month-budget');
    if (budgetEl && budgetEl.dataset.bwcPinBound !== '1') {
      budgetEl.dataset.bwcPinBound = '1';
      syncCockpitPinTag(budgetEl);
      new MutationObserver(() => {
        if (LedgerThemes.current() !== id) return;
        syncCockpitPinTag(budgetEl);
      }).observe(budgetEl, { childList: true });
    }
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.bwcRailBound === '1') return;
    rail.dataset.bwcRailBound = '1';
    syncQuickRail(rail);
    new MutationObserver(() => {
      if (LedgerThemes.current() !== id) return;
      syncQuickRail(rail);
    }).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const home = dom.querySelector('#home');

    if (home) {
      const header = document.createElement('div');
      header.className = 'bwc-hd-header';
      header.setAttribute('aria-hidden', 'true');
      header.innerHTML = '<div class="bwc-hd-title"><strong>超能陆战队</strong><span>旧京山桥畔钱包护理站</span></div>';
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「我的钱包健康指数几分」';
      }

      syncQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '财务体征极佳 · 无漏气';
      }
    }

    for (const button of dom.querySelectorAll('#home .hub-service')) {
      const svc = button.dataset.service;
      const assetName = primaryServices.has(svc) ? ('cushion-' + svc) : svc;
      button.querySelector('.hub-icon').firstElementChild.replaceWith(hdFigure(assetName));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the SVG node that FluidMotion measures, and the button that owns navigation.
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', hdArt(isManual ? 'nav-center-pod.webp' : navIcons[button.dataset.tab]));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(image);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else {
        const text = navLabels[button.dataset.tab];
        if (text) {
          button.setAttribute('aria-label', text);
          const span = button.querySelector('.nav-face > span');
          if (span) span.textContent = text;
        }
      }
    }

    for (const [entry, name] of Object.entries(profile)) {
      const slot = dom.querySelector('#' + entry + ' > .profile-icon');
      if (slot) { slot.classList.add('bwc-profile-object'); slot.replaceChildren(figure(name)); }
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', () => {
        if (LedgerThemes.current() !== id) return;
        bindQuickRailObserver();
      }, { once: true });
    } else {
      queueMicrotask(() => {
        if (LedgerThemes.current() !== id) return;
        bindQuickRailObserver();
      });
    }

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'theme-card bridge-care-card';
    card.innerHTML = '<span class="bridge-care-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></span>';
    card.append(figure('wallet-station'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title, extended: true, shell, catalogCard,
    root: pack,
    styles: [...layout.styles, 'layout.css', 'care-suite.css', 'home.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, pack + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (!caption) return;
      caption.textContent = scenes[scene];
      if (scene === 'manual' && typeof window.LedgerNative?.auditionBridgeWalletCare === 'function') {
        const listen = document.createElement('button');
        listen.type = 'button';
        listen.className = 'bwc-try-sound';
        listen.textContent = '试听钱包扣合声';
        listen.onclick = () => { listen.textContent = window.LedgerNative.auditionBridgeWalletCare() || '试听钱包扣合声'; };
        caption.append(' ', listen);
      }
    },
    postedNotice(message) {
      const notice = document.createDocumentFragment();
      const receipt = figure('objects/posted-slip');
      receipt.className = 'bwc-posted-slip';
      notice.append(receipt, document.createTextNode(message));
      return notice;
    }
  });
}
