'use strict';

{
  const id = 'theme-elixir-vault';
  const themeRoot = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => themeRoot + 'assets/' + name + '.webp';
  const homeArt = name => themeRoot + 'assets/home-hd/' + name;
  const scenes = {
    home: '竞技场 · 哥布林钱袋', ledger: '王国账簿 · 收支与筛选', manual: '圣水工坊 · 记账键盘',
    plans: '传奇宝箱 · 心愿与缴费', settings: '领地大厅 · 我的账本', picker: '哨塔日历 · 月份选择'
  };

  function figure(name) {
    const image = document.createElement('img');
    image.alt = '';
    image.draggable = false;
    image.src = art(name);
    return image;
  }

  function figureHome(file) {
    const image = document.createElement('img');
    image.alt = '';
    image.draggable = false;
    image.src = homeArt(file);
    return image;
  }

  function tuneQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    if (chips.length >= 3) {
      const third = chips[2];
      const textSpan = third.querySelector('.hub-rail-face > span:last-child');
      if (textSpan && textSpan.textContent !== '三皇冠稳守预算') {
        textSpan.textContent = '三皇冠稳守预算';
      }
    }
  }

  function bindLiveQuickRail() {
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail || liveRail.dataset.evBound === '1') return;
    liveRail.dataset.evBound = '1';
    tuneQuickRail(liveRail);
    new MutationObserver(() => tuneQuickRail(liveRail)).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const home = frame.content.querySelector('#home');
    home.classList.add('elixir-home');

    const banners = document.createElement('div');
    banners.className = 'ev-side-banners';
    banners.setAttribute('aria-hidden', 'true');
    home.prepend(banners);

    const towers = document.createElement('div');
    towers.className = 'ev-arena-towers';
    towers.setAttribute('aria-hidden', 'true');
    home.prepend(towers);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) {
      omniCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「本月圣水金币攒多少」';
    }

    const quickRail = home.querySelector('#hub-quick-rail');
    tuneQuickRail(quickRail);

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) {
      monthBudget.dataset.steadyLabel = '圣水满格 · 零费卡手';
    }

    for (const button of home.querySelectorAll('.hub-service[data-service]')) {
      const key = button.dataset.service;
      const isPrimary = Boolean(button.closest('.hub-primary'));
      // Replace the illustration only: the reimbursement count (#hub-reimburse-count.hub-badge) is its live sibling.
      const first = button.querySelector('.hub-icon > :first-child');
      if (first) {
        first.replaceWith(figureHome((isPrimary ? 'pri-' : 'sec-') + key + '.webp'));
      }
    }

    const navMap = {
      home: 'nav-home.webp',
      ledger: 'nav-ledger.webp',
      plans: 'nav-plans.webp',
      settings: 'nav-settings.webp'
    };
    const nav = frame.content.querySelector('#primary-navigation');
    nav.classList.add('elixir-nav');
    for (const button of nav.querySelectorAll('.nav-item')) {
      // FluidMotion measures this SVG when it opens the original manual entry sheet.
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : navMap[button.dataset.tab]));
      image.setAttribute('width', '100');
      image.setAttribute('height', '100');
      image.setAttribute('preserveAspectRatio', 'xMidYMid meet');
      svg.setAttribute('viewBox', '0 0 100 100');
      svg.replaceChildren(image);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!svg.nextElementSibling) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) {
          svg.nextElementSibling.textContent = '明细';
        }
      }
    }

    const profile = {
      'profile-assets-entry': 'objects/vault', 'profile-recognition-entry': 'objects/recognition',
      'profile-invite-entry': 'objects/invite', 'profile-memory-lane': 'objects/almanac',
      'backup': 'objects/archive', 'profile-theme': 'objects/crown', 'profile-app-lock': 'objects/privacy-lock',
      'profile-privacy': 'credit', 'profile-feedback': 'objects/feedback', 'profile-about': 'objects/satchel'
    };
    for (const [key, name] of Object.entries(profile)) {
      const icon = frame.content.querySelector('#' + key + ' > .profile-icon');
      if (icon) {
        icon.classList.add('ev-profile-emblem');
        icon.replaceChildren(figure(name));
      }
    }
    frame.content.querySelector('#t2-sticker-title').textContent = '分类徽章';
    frame.content.querySelector('#t2-rp-change').textContent = '换徽章 ›';
    frame.content.querySelector('#t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');

    queueMicrotask(bindLiveQuickRail);
    document.addEventListener('DOMContentLoaded', bindLiveQuickRail, { once: true });

    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card elixir-vault-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="elixir-vault-card-copy"><strong data-theme-title></strong>' +
      '<span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b>' +
      '<b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('courier'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title: '部落冲突与皇室战争', extended: true, shell, catalogCard,
    root: themeRoot,
    styles: [...layout.styles, 'layout.css', 'citadel.css', 'arena.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, themeRoot + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = scenes[scene];
    },
    postedNotice(text) {
      const content = document.createDocumentFragment();
      const mark = figure('objects/receipt');
      mark.className = 'ev-posted-mark';
      content.append(mark, document.createTextNode(text));
      return content;
    }
  });
}
