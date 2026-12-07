'use strict';

{
  const id = 'theme-47';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const prop = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = file => root + 'assets/home-iceroom/' + file;
  const scenes = {
    home: '冰室账本与本月钱袋',
    ledger: '收支账单',
    manual: '记一笔与金额键盘',
    plans: '心愿储蓄与缴费计划',
    settings: '我的与主题装扮',
    picker: '选择账单月份',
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
  const tools = {
    'profile-recognition-entry': 'receipt',
    'profile-invite-entry': 'gift',
    'profile-assets-entry': 'budget',
    'profile-memory-lane': 'postcard',
    backup: 'books',
    'profile-theme': 'shop',
    'profile-app-lock': 'credit',
    'profile-privacy': 'empty-basket',
    'profile-feedback': 'tea-set',
    'profile-about': 'pig',
  };

  function illustration(key) {
    const image = document.createElement('img');
    image.alt = '';
    image.draggable = false;
    image.src = prop(key);
    return image;
  }

  function homeIllustration(file) {
    const image = document.createElement('img');
    image.alt = '';
    image.draggable = false;
    image.src = homeArt(file);
    return image;
  }

  function syncQuickRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const spans = third.querySelectorAll('.hub-rail-face span');
    const labelSpan = spans.length ? spans[spans.length - 1] : third.querySelector('.hub-rail-face');
    if (labelSpan && labelSpan.textContent !== '少买一杯冻柠茶') {
      labelSpan.textContent = '少买一杯冻柠茶';
    }
    if (third.hasAttribute('data-rail-query') && third.getAttribute('data-rail-query') !== '少买一杯冻柠茶') {
      third.setAttribute('data-rail-query', '少买一杯冻柠茶');
    }
  }

  function mountQuickRailObserver() {
    if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.cafe47RailObserved === '1') return;
    rail.dataset.cafe47RailObserved = '1';
    syncQuickRailChip(rail);
    new MutationObserver(() => {
      if (typeof LedgerThemes !== 'undefined' && LedgerThemes.current() !== id) return;
      syncQuickRailChip(rail);
    }).observe(rail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;

    const home = tree.querySelector('#home');
    if (home) {
      const header = document.createElement('div');
      header.className = 'cafe47-iceroom-header';
      header.setAttribute('aria-hidden', 'true');
      const panorama = homeIllustration('iceroom-header.webp');
      panorama.width = 1440;
      panorama.height = 432;
      panorama.fetchPriority = 'high';
      header.append(panorama);
      home.prepend(header);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年菠萝油奶茶多少」';
      }

      syncQuickRailChip(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '脚踏实地·攒钱去海岛';
      }
    }

    for (const button of tree.querySelectorAll('#home .hub-service')) {
      // Only replace the art. The reimbursement counter (#hub-reimburse-count) remains a separate live node.
      button.querySelector('.hub-icon').firstElementChild.replaceWith(homeIllustration(button.dataset.service + '.webp'));
    }

    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg') || button.querySelector('svg');
      const isManual = button.id === 'manual-add';
      // Retain the actual SVG origin used by the transition into manual entry.
      const icon = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      icon.setAttribute('width', '64');
      icon.setAttribute('height', '64');
      icon.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navIcons[button.dataset.tab]));
      svg.replaceChildren(icon);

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

    for (const [toolId, key] of Object.entries(tools)) {
      const icon = tree.getElementById(toolId)?.querySelector('.profile-icon');
      if (icon) {
        icon.classList.add('cafe47-tool');
        icon.replaceChildren(illustration(key));
      }
    }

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

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card cafe47-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="cafe47-caption"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(illustration('postcard'));
    return card;
  }

  LedgerThemes.register({
    ...layout,
    id,
    root,
    extended: true,
    title: '春田花花冰室与马尔代夫存钱猪',
    shell,
    catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/ice-room.css', 'foundation/home-iceroom.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[scene];
    },
  });
}
