'use strict';

{
  const id = 'theme-45';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeHd = name => root + 'assets/home-hd/' + name;
  const tools = {
    'profile-recognition-entry': 'camera', 'profile-invite-entry': 'gift', 'profile-assets-entry': 'budget',
    'profile-memory-lane': 'gear', backup: 'books', 'profile-theme': 'aa', 'profile-app-lock': 'lock',
    'profile-privacy': 'lock', 'profile-feedback': 'tools', 'profile-about': 'home',
  };
  const scenes = {
    home: '积木金库与钱袋中枢', ledger: '收支账单与颗粒分类', manual: '记一笔与光面砖键盘',
    plans: '心愿别墅与缴费计划', settings: '我的账本与装扮', picker: '选择账单月份',
  };

  function piece(name) {
    const img = document.createElement('img');
    img.src = object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncBrickQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const wishChip = chips[2];
    if (!wishChip) return;
    const label = wishChip.querySelector('.hub-rail-face > span:last-child') || wishChip.querySelector('span');
    if (label && label.textContent !== '拼搭心愿套装') {
      label.textContent = '拼搭心愿套装';
    }
    if (wishChip.dataset.service !== 'wishes') {
      wishChip.removeAttribute('data-rail-query');
      wishChip.dataset.service = 'wishes';
    }
  }

  function syncCockpitHeroArt(host) {
    if (!host) return;
    const targetSrc = homeHd('cockpit-hero.webp');
    for (const img of host.querySelectorAll('.hub-clay-art, .hub-unconf-art')) {
      if (img.getAttribute('src') !== targetSrc) {
        img.setAttribute('src', targetSrc);
      }
    }
  }

  function syncFeedWishArt(feed) {
    if (!feed) return;
    const wishSrc = homeHd('sec-wishes.webp');
    for (const img of feed.querySelectorAll('.hub-spot-clay')) {
      const cur = img.getAttribute('src') || '';
      if (cur.endsWith('/wish-jar-clay.webp') && cur !== wishSrc) {
        img.setAttribute('src', wishSrc);
      }
    }
  }

  function mountBrickHomeObservers() {
    const rail = document.getElementById('hub-quick-rail');
    if (rail && rail.dataset.brick45RailMounted !== '1') {
      rail.dataset.brick45RailMounted = '1';
      syncBrickQuickRail(rail);
      new MutationObserver(() => syncBrickQuickRail(rail)).observe(rail, { childList: true });
    }

    const budgetHost = document.getElementById('hub-month-budget');
    if (budgetHost && budgetHost.dataset.brick45BudgetMounted !== '1') {
      budgetHost.dataset.brick45BudgetMounted = '1';
      syncCockpitHeroArt(budgetHost);
      new MutationObserver(() => syncCockpitHeroArt(budgetHost)).observe(budgetHost, { childList: true });
    }

    const feed = document.getElementById('hub-feed');
    if (feed && feed.dataset.brick45FeedMounted !== '1') {
      feed.dataset.brick45FeedMounted = '1';
      syncFeedWishArt(feed);
      new MutationObserver(() => syncFeedWishArt(feed)).observe(feed, { childList: true, subtree: true });
    }
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = base.shell(pages, assets);
    const tree = frame.content;

    const home = tree.querySelector('#home');
    if (home) {
      const bankScene = document.createElement('div');
      bankScene.className = 'bk-bank-scene';
      bankScene.setAttribute('aria-hidden', 'true');
      home.prepend(bankScene);
    }

    const search = tree.querySelector('#hub-search');
    if (search) {
      const omniIcon = search.querySelector('.hub-omni-icon');
      if (omniIcon) {
        omniIcon.replaceChildren();
      }
      const omniCopy = search.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年模玩积木花多少」';
      }
    }

    syncBrickQuickRail(tree.querySelector('#hub-quick-rail'));

    const monthBudget = tree.querySelector('#hub-month-budget');
    if (monthBudget) {
      monthBudget.dataset.steadyLabel = '大师级省钱达成';
    }

    for (const tile of tree.querySelectorAll('#home .hub-service[data-service]')) {
      // Replace only firstElementChild so #hub-reimburse-count.hub-badge stays intact.
      const isPrimary = Boolean(tile.closest('.hub-primary'));
      const img = document.createElement('img');
      img.src = homeHd((isPrimary ? 'pri-' : 'sec-') + tile.dataset.service + '.webp');
      img.alt = '';
      img.draggable = false;
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(img);
    }

    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the original SVG on #manual-add and sibling tabs as FluidMotion's origin.
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const svg = button.querySelector('.nav-face > svg');
      const img = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 256 256');
      img.setAttribute('width', '256');
      img.setAttribute('height', '256');
      img.setAttribute('href', homeHd('nav-' + key + '.webp'));
      svg.replaceChildren(img);

      if (key === 'manual') {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else if (key === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
      }
    }

    for (const [entry, art] of Object.entries(tools)) {
      const mark = tree.querySelector('#' + entry + ' > .profile-icon');
      if (mark) {
        mark.classList.add('brick45-piece');
        mark.replaceChildren(piece(art));
      }
    }

    queueMicrotask(mountBrickHomeObservers);
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card brick45-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(piece('budget'));
    return card;
  }

  function postedNotice(text) {
    const receipt = document.createDocumentFragment();
    receipt.append(piece('check'), document.createTextNode(text));
    return receipt;
  }

  LedgerThemes.register({
    ...base, id, root, extended: true, title: '颗粒积木金库与紫金圆币', shell, catalogCard, postedNotice,
    components: {...base.components, 'wish-lifecycle-view': ctx =>
      base.components['wish-lifecycle-view']({...ctx, wishCardIcon: kind =>
        kind === 'pig' && !ctx.goal.photoKey
          ? '<img class="plan-jar" alt="" decoding="async" src="' + object(ctx.ready ? 'wishes' : 'hero') + '">'
          : ctx.wishCardIcon(kind)})},
    styles: [...base.styles, 'foundation/layout.css', 'foundation/brick.css', 'foundation/brick-home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(k => [k, root + 'previews/' + k + '.webp'])),
    previewScene(key) {
      const note = document.getElementById('t2-scene-desc');
      if (note) note.textContent = scenes[key];
    },
    roundWishPercent(value, scale) {
      const rounded = Math.round(value * scale) / scale;
      return value < 100 ? Math.min(100 - 1 / scale, rounded) : rounded;
    },
  });
}
