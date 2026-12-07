'use strict';

{
  const id = 'theme-lunar-prism-ledger';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const hdArt = name => root + 'assets/home-hd/' + name;
  const sceneNames = {
    home: '晨曦露台与月光钱袋', ledger: '月纹手账 · 收支明细', manual: '心月胸针 · 珐琅键盘',
    plans: '银水晶心愿与缴费日程', settings: '露娜的收藏匣', picker: '月相索引 · 账单月份'
  };
  // Decorative stationery only. The shared controllers still own routes, data, and form state.
  const chapters = {
    journal: 'ledger ledger-books import backup-center bill-search',
    letter: 'reimbursements screenshot-review active-hub pending-hub',
    crystal: 'plans goal-editor goal-detail wish-archive wish-savings milestones',
    ephemeris: 'stats trend expense-category monthly-review annual-bill cashflow-calendar',
    vault: 'assets account-add asset-checkup asset-review-editor budget-center',
    calendar: 'payment-editor payment-plans installments credit-cycles',
    brooch: 'manual smart-entry global-search',
    keepsake: 'shared-aa social-ledger gear-studio cooling-pool invite-hub memory-gallery',
    luna: 'settings account-profile themes theme-preview about-app about-updates about-licenses-page',
    locket: 'privacy-lock data-privacy vip-benefits vip-plans help-feedback support-ticket-detail recognition-settings'
  };
  const tools = {
    'profile-assets-entry': 'entries/budget', 'profile-recognition-entry': 'objects/crystal',
    'profile-invite-entry': 'entries/gift', 'profile-memory-lane': 'entries/calendar', backup: 'objects/journal',
    'profile-theme': 'objects/bow', 'profile-app-lock': 'objects/privacy-lock',
    'profile-privacy': 'objects/privacy-lock', 'profile-feedback': 'entries/reimburse', 'profile-about': 'objects/luna'
  };
  const navSprites = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp'
  };
  function picture(asset) {
    const img = document.createElement('img');
    img.src = root + 'assets/' + asset + '.webp';
    img.alt = '';
    img.draggable = false;
    return img;
  }
  function hdPicture(file) {
    const img = document.createElement('img');
    img.src = hdArt(file);
    img.alt = '';
    img.draggable = false;
    img.decoding = 'async';
    return img;
  }
  function tuneQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (third) {
      third.dataset.railQuery = '今年美妆裙装花多少';
      const txt = third.querySelector('.hub-rail-face > span:last-child');
      if (txt && txt.textContent !== '代表月亮守住钱包') {
        txt.textContent = '代表月亮守住钱包';
      }
    }
  }
  function observeQuickRail() {
    const rail = document.getElementById('hub-quick-rail');
    if (!rail || rail.dataset.lpRailObserved) return;
    rail.dataset.lpRailObserved = '1';
    tuneQuickRail(rail);
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) tuneQuickRail(rail);
    }).observe(rail, {childList: true});
  }
  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    for (const [chapter, pagesInChapter] of Object.entries(chapters)) {
      for (const page of pagesInChapter.split(' ')) dom.getElementById(page).dataset.lunarChapter = chapter;
    }

    const home = dom.querySelector('#home');
    const skyline = document.createElement('div');
    skyline.className = 'lp-moon-skyline';
    skyline.setAttribute('aria-hidden', 'true');
    home.prepend(skyline);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) omniCopy.innerHTML = '搜账单·查<b>功能</b>·问「今年美妆裙装花多少」';

    tuneQuickRail(home.querySelector('#hub-quick-rail'));

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) monthBudget.dataset.steadyLabel = '月棱镜守护 · 结余闪耀';

    for (const button of home.querySelectorAll('[data-service]')) {
      const key = button.dataset.service;
      if (!key) continue;
      const iconBox = button.querySelector('.hub-icon');
      if (!iconBox || !iconBox.firstElementChild) continue;
      const isPrimary = Boolean(button.closest('.hub-primary'));
      iconBox.firstElementChild.replaceWith(hdPicture((isPrimary ? 'pri-' : 'sec-') + key + '.webp'));
    }

    // FluidMotion measures this SVG. Keep its node and the real beginManual() button.
    for (const navBtn of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = navBtn.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = navBtn.id === 'manual-add';
      const spriteFile = isManual ? 'nav-manual.webp' : navSprites[navBtn.dataset.tab];
      if (!spriteFile) continue;
      const vbW = isManual ? '640' : '280';
      const vbH = isManual ? '330' : '280';
      svg.setAttribute('viewBox', `0 0 ${vbW} ${vbH}`);
      const imgNode = document.createElementNS(svg.namespaceURI, 'image');
      imgNode.setAttribute('width', vbW);
      imgNode.setAttribute('height', vbH);
      imgNode.setAttribute('href', hdArt(spriteFile));
      svg.replaceChildren(imgNode);

      if (isManual) {
        navBtn.setAttribute('aria-label', '记一笔');
        if (!svg.nextElementSibling) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (navBtn.dataset.tab === 'ledger') {
        navBtn.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, asset] of Object.entries(tools)) {
      const slot = dom.querySelector('#' + key + ' > .profile-icon');
      if (slot) {slot.classList.add('lpr-charm'); slot.replaceChildren(picture(asset));}
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', observeQuickRail, {once: true});
    } else {
      queueMicrotask(observeQuickRail);
    }
    return frame.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = 'theme-card lunar-prism-card';
    card.innerHTML = '<span class="lpr-swatch-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></span>';
    card.append(picture('objects/luna'));
    return card;
  }
  LedgerThemes.register({...layout, id, root, title: '月棱镜与露娜账本', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'enamel.css', 'surfaces.css', 'home.css'],
    preview: Object.fromEntries(Object.keys(sceneNames).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = sceneNames[scene];
    },
    postedNotice(message) {
      const seal = picture('objects/bow');
      seal.className = 'lpr-stamped';
      const notice = document.createDocumentFragment();
      notice.append(seal, document.createTextNode(message));
      return notice;
    }
  });
}
