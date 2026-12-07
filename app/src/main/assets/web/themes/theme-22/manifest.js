'use strict';

{
  const id = 'theme-22', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = key => root + 'assets/home-crayon/' + key + '.webp';
  const scenes = {
    home: '美伢的家庭收据与本月钱袋', ledger: '家计簿收支明细', picker: '翻到想查的月份',
    manual: '分类贴纸和蜡笔键盘', plans: '储蓄罐与缴费日历', settings: '我的家庭手账',
  };
  const navIcons = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings',
  };
  const navLabels = {
    home: '首页',
    ledger: '明细',
    plans: '计划',
    settings: '我的',
  };

  function art(name) {
    const img = document.createElement('img');
    img.src = object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeSprite(name) {
    const img = document.createElement('img');
    img.src = homeArt(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncMisaeQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    if (labelSpan && labelSpan.textContent !== '超市限时半价抢') {
      labelSpan.textContent = '超市限时半价抢';
    }
    if (third.hasAttribute('data-rail-query') && third.getAttribute('data-rail-query') !== '超市限时半价抢') {
      third.setAttribute('data-rail-query', '超市限时半价抢');
    }
  }

  function mountMisaeQuickRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.misaeRailObserved === '1') return;
    rail.dataset.misaeRailObserved = '1';
    syncMisaeQuickRail(rail);
    new MutationObserver(() => {
      if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
      syncMisaeQuickRail(rail);
    }).observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const nodes = template.content;

    const home = nodes.querySelector('#home');
    if (home) {
      const header = document.createElement('div');
      header.className = 'misae-home-header';
      header.setAttribute('aria-hidden', 'true');
      const panorama = homeSprite('kasukabe-header');
      panorama.width = 1440;
      panorama.height = 420;
      panorama.fetchPriority = 'high';
      header.append(panorama);
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年巧克比零食多少」';
      }

      syncMisaeQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '严防超支·大作战';
      }
    }

    for (const tile of nodes.querySelectorAll('#home .hub-service')) {
      // Leave the reimbursement badge (#hub-reimburse-count), focus target and routing on the original button.
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(homeSprite(tile.dataset.service));
    }

    for (const tab of nodes.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = tab.querySelector('.nav-face > svg');
      const isManual = tab.id === 'manual-add';
      // The motion controller uses this SVG as its source rect when opening the keypad.
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual' : navIcons[tab.dataset.tab]));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(image);

      if (isManual) {
        tab.setAttribute('aria-label', '记一笔');
        if (!tab.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else {
        const text = navLabels[tab.dataset.tab];
        if (text) {
          tab.setAttribute('aria-label', text);
          const span = tab.querySelector('.nav-face > span');
          if (span) span.textContent = text;
        }
      }
    }

    const profile = {
      'profile-recognition-entry': 'camera', 'profile-invite-entry': 'gift', 'profile-memory-lane': 'notebook',
      backup: 'books', 'profile-theme': 'budget', 'profile-app-lock': 'shiro', 'profile-privacy': 'house',
      'profile-feedback': 'phone', 'profile-about': 'shin',
    };
    for (const [key, name] of Object.entries(profile)) {
      const icon = nodes.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('misae-cutout'); icon.replaceChildren(art(name)); }
    }

    nodes.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="misae_chocobi" aria-pressed="false"><i aria-hidden="true" class="t2-w-skin-dot misae-swatch"></i><span>春日部家计簿</span><em class="t2-w-skin-vip">VIP</em></button>');

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', () => {
        if (LedgerThemes.current() !== id) return;
        mountMisaeQuickRailObserver();
      }, { once: true });
    } else {
      queueMicrotask(() => {
        if (LedgerThemes.current() !== id) return;
        mountMisaeQuickRailObserver();
      });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.className = 'theme-card misae-cover';
    card.innerHTML = '<div class="misae-cover-label"><small>蜡笔小新</small><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(art('hero'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '美伢的家计簿与巧克比', extended: true, shell, catalogCard,
    styles: [
      ...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')),
      'foundation/layout.css',
      'foundation/crayon.css',
      'foundation/home-crayon.css',
    ],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[scene];
    },
  });
}
