'use strict';

{
  const id = 'theme-11';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-weeding/' + name;
  const scenes = {
    home: '除草打工与本月钱袋', ledger: '账本与收支明细', picker: '账单月份选择',
    manual: '手绘分类与记账键盘', plans: '缴费计划与心愿储蓄', settings: '我的账本与装扮',
  };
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

  function syncQuickRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    if (labelSpan && labelSpan.textContent !== '除草打工补贴') {
      labelSpan.textContent = '除草打工补贴';
    }
    if (third.hasAttribute('data-rail-query') && third.getAttribute('data-rail-query') !== '除草打工补贴') {
      third.setAttribute('data-rail-query', '除草打工补贴');
    }
  }

  function mountQuickRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.weedRailObserved === '1') return;
    rail.dataset.weedRailObserved = '1';
    syncQuickRailChip(rail);
    new MutationObserver(() => {
      if (LedgerThemes.current() !== id) return;
      syncQuickRailChip(rail);
    }).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);

    const home = tpl.content.querySelector('#home');
    if (home) {
      const header = document.createElement('div');
      header.className = 'weed-meadow-header';
      header.setAttribute('aria-hidden', 'true');
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年拉面泡芙多少」';
      }

      syncQuickRailChip(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '努力除草攒钱中';
      }
    }

    for (const btn of tpl.content.querySelectorAll('#home .hub-service')) {
      const img = document.createElement('img');
      img.alt = '';
      img.draggable = false;
      img.src = homeArt(btn.dataset.service + '.webp');
      // Replace only the illustration, never the live reimbursement count (#hub-reimburse-count).
      btn.querySelector('.hub-icon').firstElementChild.replaceWith(img);
    }

    for (const btn of tpl.content.querySelectorAll('#primary-navigation .nav-item')) {
      // The manual-entry animation measures this SVG as its origin.
      const svg = btn.querySelector('.nav-face > svg') || btn.querySelector('svg');
      const isManual = btn.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navIcons[btn.dataset.tab]));
      svg.replaceChildren(image);

      if (isManual) {
        btn.setAttribute('aria-label', '记一笔');
        if (!btn.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else {
        const text = navLabels[btn.dataset.tab];
        if (text) {
          btn.setAttribute('aria-label', text);
          const span = btn.querySelector('.nav-face > span');
          if (span) span.textContent = text;
        }
      }
    }

    tpl.content.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('afterbegin',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="weeding" aria-pressed="false"><i class="t2-w-skin-dot weed-skin-dot" aria-hidden="true"></i><span>除草打工记</span><em class="t2-w-skin-vip">VIP</em></button>');

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', () => {
        if (LedgerThemes.current() !== id) return;
        mountQuickRailObserver();
      }, { once: true });
    } else {
      queueMicrotask(() => {
        if (LedgerThemes.current() !== id) return;
        mountQuickRailObserver();
      });
    }

    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card weed-catalog';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="weed-copy"><strong data-theme-title></strong><div class="weed-tags"><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div><span>查看预览 ›</span></div><img src="' + art('wages') + '" loading="lazy" alt="">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '吉伊卡哇 Chiikawa · 除草打工记', shell, catalogCard,
    styles: [...layout.styles.filter(s => !s.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/weeding.css', 'foundation/home-weeding.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    },
  });
}
