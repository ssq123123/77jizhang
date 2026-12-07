'use strict';

{
  const id = 'theme-7';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '青绿山水 · 西行钱袋', ledger: '经册账本 · 收支明细', manual: '工笔分类 · 记账键盘',
    plans: '行囊心愿 · 缴费计划', settings: '我的账本与装扮', picker: '账单月份选择',
  };
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const homeArt = name => root + 'assets/home-journey/' + name + '.webp';

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '八十一难守住盘缠') {
      span.textContent = '八十一难守住盘缠';
    }
    if (third.getAttribute('data-rail-query') !== '西行盘缠') {
      third.setAttribute('data-rail-query', '西行盘缠');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.jw7Observed === '1') return;
    liveRail.dataset.jw7Observed = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const nodes = template.content;
    const home = nodes.querySelector('#home');

    if (home) {
      const scenic = document.createElement('div');
      scenic.className = 'jw7-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML = '<div class="jw7-seal-plaque"><b>西行取经</b><b>通关文牒</b></div>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「西行盘缠斋饭花多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '功德圆满 · 盘缠充裕';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        const img = document.createElement('img');
        img.src = homeArt(button.dataset.service);
        img.alt = '';
        img.draggable = false;
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(img);
      }
    }

    for (const button of nodes.querySelectorAll('#primary-navigation .nav-item')) {
      // The record-sheet transition measures this SVG; keep it as .nav-face > svg.
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const ns = svg.namespaceURI;
      svg.setAttribute('viewBox', '0 0 64 64');
      const img = document.createElementNS(ns, 'image');
      img.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
      img.setAttribute('width', '64');
      img.setAttribute('height', '64');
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

    nodes.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="journey_west" aria-pressed="false"><i class="t2-w-skin-dot jw-skin-dot" aria-hidden="true"></i><span>西行取经</span><em class="t2-w-skin-vip">VIP</em></button>');

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card jw-catalog-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="jw-edition"><span>主题 07</span><strong data-theme-title></strong>'
      + '<div class="jw-edition-tags"><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div>'
      + '<span class="jw-edition-link">查看预览 ›</span></div>'
      + '<img src="' + root + 'assets/budget-cockpit-clay.webp" alt="" class="jw-cover-monkey" decoding="async">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title: '西游记 · 西行取经', root, extended: true, shell, catalogCard,
    styles: [...layout.styles, 'foundation/surface-layout.css', 'foundation/journey.css', 'foundation/home-journey.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    },
  });
}
