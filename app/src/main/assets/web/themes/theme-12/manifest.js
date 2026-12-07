'use strict';

{
  const id = 'theme-12';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = key => root + 'assets/home-patisserie/' + key + '.webp';
  const navIcons = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const scenes = {home:'云端甜品柜与月度钱袋', ledger:'账本与收支明细', manual:'记一笔与甜品键盘',
    plans:'缴费计划与心愿储蓄', settings:'我的与主题装扮', picker:'账单月份选择'};

  function patchQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const span = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face span');
    if (span && span.textContent !== '云朵甜品心愿单') {
      span.textContent = '云朵甜品心愿单';
    }
    if (third.getAttribute('data-rail-query') !== '下午茶甜品') {
      third.setAttribute('data-rail-query', '下午茶甜品');
    }
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.cp12Observed === '1') return;
    liveRail.dataset.cp12Observed = '1';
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
      scenic.className = 'cp12-scenic-header';
      scenic.setAttribute('aria-hidden', 'true');
      scenic.innerHTML = '<span class="cp12-marquee-plaque"><b>三丽鸥 · 云端甜品账房</b></span>';
      home.prepend(scenic);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年下午茶甜品花多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '甜度满分 · 结余蓬松';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        const image = document.createElement('img');
        image.draggable = false;
        image.alt = '';
        image.src = homeArt(button.dataset.service);
        const first = button.querySelector('.hub-icon')?.firstElementChild;
        if (first) first.replaceWith(image);
      }
    }

    for (const button of nodes.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion anchors the sheet to this SVG; its parent is the actual touch target.
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[button.dataset.tab]));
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

    nodes.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('afterbegin',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="cloud_patisserie" aria-pressed="false"><i class="t2-w-skin-dot cp12-dot" aria-hidden="true"></i><span>云端甜品账房</span><em class="t2-w-skin-vip">VIP</em></button>');

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card cp12-catalog';
    card.setAttribute('role','button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="cp12-card-copy"><strong data-theme-title></strong><div><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div><span>查看预览 ›</span></div><img src="' + art('hero') + '" alt="" loading="lazy">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title:'三丽鸥 Sanrio · 云端甜品账房', extended:true, shell, catalogCard,
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/patisserie.css', 'foundation/home-patisserie.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
  });
}
