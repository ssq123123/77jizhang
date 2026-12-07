'use strict';

{
  const id = 'theme-grapevine-gold-seed';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const homeHd = name => root + 'assets/home-hd/' + name;
  const sceneNames = {
    home: '葡萄架下的账房和钱币幼苗',
    ledger: '蓝布线装收支簿',
    manual: '绣片分类与木制数字键',
    plans: '心愿布袋与缴费挂历',
    settings: '账房名帖与个人装扮',
    picker: '账簿里的月份绸签',
  };
  const navIcons = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };

  function objectImage(name) {
    const image = document.createElement('img');
    image.src = root + 'assets/' + name + '.webp';
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function homeHdImage(name) {
    const image = document.createElement('img');
    image.src = homeHd(name + '.webp');
    image.alt = '';
    image.draggable = false;
    return image;
  }

  const profileObjects = {
    '#profile-assets-entry': 'objects/scales', '#profile-recognition-entry': 'objects/receipt',
    '#profile-invite-entry': 'entries/gift', '#profile-memory-lane': 'entries/gear',
    '#backup': 'objects/lockbox', '#profile-theme': 'entries/budget',
    '.profile-haptics-row': 'objects/widget-voice', '#profile-app-lock': 'objects/privacy-lock',
    '#profile-privacy': 'privacy-shield', '#profile-feedback': 'objects/inkstand',
    '#profile-about': 'objects/donkey',
  };

  function syncQuickRailChips(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    if (third.getAttribute('data-rail-query') !== '智斗乱花钱省下多少金子') {
      third.removeAttribute('data-service');
      third.setAttribute('data-rail-query', '智斗乱花钱省下多少金子');
    }
    const textSpan = third.querySelector('.hub-rail-face > span:last-child');
    if (textSpan && textSpan.textContent !== '沙地种金 · 智慧生财') {
      textSpan.textContent = '沙地种金 · 智慧生财';
    }
  }

  function ensureQuickRailObserver() {
    if (LedgerThemes.current() !== id) return;
    // Ensure relative url("assets/...") tokens inside materials.css resolve cleanly across theme-2/pages/*.css
    const absAsset = file => new URL(root + 'assets/' + file, document.baseURI).href;
    document.documentElement.style.setProperty('--gv-cotton', `url("${absAsset('linen.webp')}")`);
    document.documentElement.style.setProperty('--gv-ribbon', `url("${absAsset('ikat.webp')}")`);
    document.documentElement.style.setProperty('--gv-bound', `url("${absAsset('indigo.webp')}") center/8rem auto, #31465a`);

    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.gvHdObserved === '1') return;
    rail.dataset.gvHdObserved = '1';
    syncQuickRailChips(rail);
    const observer = new MutationObserver(() => {
      if (LedgerThemes.current() === id) syncQuickRailChips(rail);
    });
    observer.observe(rail, { childList: true });
  }

  function shell(pages, assets) {
    if (document.documentElement.dataset.ledgerTheme === id) {
      const absAsset = file => new URL(root + 'assets/' + file, document.baseURI).href;
      document.documentElement.style.setProperty('--gv-cotton', `url("${absAsset('linen.webp')}")`);
      document.documentElement.style.setProperty('--gv-ribbon', `url("${absAsset('ikat.webp')}")`);
      document.documentElement.style.setProperty('--gv-bound', `url("${absAsset('indigo.webp')}") center/8rem auto, #31465a`);
    }
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const hdHeader = document.createElement('div');
      hdHeader.className = 'gv-hd-header';
      hdHeader.setAttribute('aria-hidden', 'true');
      home.prepend(hdHeader);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) omniCopy.textContent = '搜账单 · 查功能 · 问「智斗乱花钱省下多少金子」';

      const quickRail = home.querySelector('#hub-quick-rail');
      syncQuickRailChips(quickRail);

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) monthBudget.dataset.steadyLabel = '妙计生财 · 分毫不亏';

      for (const tile of home.querySelectorAll('.hub-service[data-service]')) {
        // Preserve sibling .hub-badge (#hub-reimburse-count) inside .hub-icon!
        tile.querySelector('.hub-icon').firstElementChild.replaceWith(homeHdImage(tile.dataset.service));
      }
    }

    for (const [selector, object] of Object.entries(profileObjects)) {
      const well = dom.querySelector(selector + ' > .profile-icon');
      if (well) {
        well.classList.add('gv-fitting');
        well.replaceChildren(objectImage(object));
      }
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Preserve real SVG inside #manual-add[aria-label] .nav-face > svg for FluidMotion origin measurement.
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const iconFile = isManual ? 'nav-manual.webp' : navIcons[button.dataset.tab];
      if (!iconFile) continue;
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      image.setAttribute('href', homeHd(iconFile));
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

    queueMicrotask(ensureQuickRailObserver);
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card gv-gold-seed-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div class="gv-card-label"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(objectImage('objects/seed-pot'));
    return card;
  }

  LedgerThemes.register({
    ...base, id, root, extended: true, title: '沙地种金子与智斗巴依账房',
    shell, catalogCard, styles: [...base.styles, 'layout.css', 'materials.css', 'courtyard.css', 'account-book.css', 'home-hd.css'],
    preview: Object.fromEntries(Object.keys(sceneNames).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = sceneNames[scene];
    },
    postedNotice(text) {
      const stamp = objectImage('objects/receipt');
      stamp.className = 'gv-posted';
      const notice = document.createDocumentFragment();
      notice.append(stamp, document.createTextNode(text));
      return notice;
    },
  });
}
