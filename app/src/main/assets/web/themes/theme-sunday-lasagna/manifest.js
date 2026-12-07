'use strict';

{
  const id = 'theme-sunday-lasagna';
  const path = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => path + 'art/' + name + '.webp';
  const homeArt = name => path + 'assets/home-lasagna/' + name;
  const sceneArt = name => path + 'assets/objects/' + name + '.webp';
  const LAZY_RAIL_LABEL = '躺平省钱 · 不出门零消费';
  const nav = {
    home: 'nav-home.webp',
    ledger: 'nav-ledger.webp',
    plans: 'nav-plans.webp',
    settings: 'nav-settings.webp',
  };
  const departments = {
    accounts: 'assets account-add asset-checkup asset-review-editor',
    planning: 'plans budget-center wish-savings goal-detail goal-editor wish-archive active-hub',
    calendar: 'payment-editor payment-plans credit-cycles cashflow-calendar installments',
    analysis: 'stats trend monthly-review expense-category annual-bill gear-studio',
    search: 'global-search bill-search import screenshot-review reimbursements',
    profile: 'settings account-profile vip-benefits vip-plans themes theme-preview invite-hub milestones memory-gallery',
    security: 'privacy-lock data-privacy backup-center about-licenses-page',
    radio: 'recognition-settings help-feedback support-ticket-detail smart-entry',
    entry: 'manual'
  };
  const profile = {
    'profile-assets-entry': 'cashbox', 'profile-recognition-entry': 'receipt-inspector',
    'profile-invite-entry': 'ticket', 'profile-memory-lane': 'ledger', backup: 'filebox',
    'profile-theme': 'account-desk', 'profile-app-lock': 'lock', 'profile-privacy': 'quiet-lock',
    'profile-feedback': 'microphone', 'profile-about': 'window-cat'
  };
  const scenes = {
    home: '周日窗台', ledger: '收据剪贴簿', manual: '桌面加法机',
    plans: '欧迪的计划台历', settings: '周日俱乐部', picker: '月历小票'
  };

  function picture(name) {
    const image = document.createElement('img');
    image.alt = '';
    image.draggable = false;
    image.src = art(name);
    return image;
  }

  function homePicture(name) {
    const image = document.createElement('img');
    image.alt = '';
    image.draggable = false;
    image.src = homeArt(name + '.webp');
    return image;
  }

  function syncQuickRailChip(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const thirdChip = chips[2];
    if (!thirdChip) return;
    const labelSpan = thirdChip.querySelector('.hub-rail-face > span:last-child') || thirdChip.querySelector('span span');
    if (labelSpan && labelSpan.textContent !== LAZY_RAIL_LABEL) {
      labelSpan.textContent = LAZY_RAIL_LABEL;
    }
  }

  function attachQuickRailObserver() {
    if (window.LedgerThemes?.current?.() !== id) return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    syncQuickRailChip(rail);
    if (rail.dataset.sunLasagnaObserved === '1') return;
    rail.dataset.sunLasagnaObserved = '1';
    const observer = new MutationObserver(() => {
      if (window.LedgerThemes?.current?.() !== id) return;
      syncQuickRailChip(rail);
    });
    observer.observe(rail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const home = frame.content.querySelector('#home');

    if (home) {
      const comicHeader = document.createElement('div');
      comicHeader.className = 'sun-comic-header';
      comicHeader.setAttribute('aria-hidden', 'true');
      home.prepend(comicHeader);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年意面披萨外卖多少」';
      }

      syncQuickRailChip(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '躺平护财 · 芝士拉丝';
      }

      for (const entry of home.querySelectorAll('.hub-service[data-service]')) {
        // Keep the live reimbursement badge and the controller's original button.
        const first = entry.querySelector('.hub-icon > :first-child');
        if (first) first.replaceWith(homePicture(entry.dataset.service));
      }
    }

    for (const button of frame.content.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      const isManual = button.id === 'manual-add';
      const stamp = document.createElementNS(svg.namespaceURI, 'image');
      stamp.setAttribute('href', homeArt(isManual ? 'nav-manual.webp' : nav[button.dataset.tab]));
      stamp.setAttribute('width', '64');
      stamp.setAttribute('height', '64');
      // FluidMotion measures this SVG when opening the existing manual sheet.
      svg.setAttribute('viewBox', '0 0 64 64');
      svg.replaceChildren(stamp);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        let label = button.querySelector('.nav-face > span');
        if (!label) {
          label = document.createElement('span');
          svg.after(label);
        }
        label.textContent = '记一笔';
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const page of frame.content.querySelectorAll('section.screen:not(#home)')) {
      page.classList.add('sunday-edition');
      page.dataset.sundayDesk = Object.keys(departments).find(key => departments[key].split(' ').includes(page.id)) || 'ledger';
      const heading = page.querySelector(':scope > header h1');
      if (heading && !heading.querySelector('button') && heading.textContent.trim()) heading.classList.add('sun-edition-heading');
    }

    for (const [spotId, name] of Object.entries(profile)) {
      const spot = frame.content.querySelector('#' + spotId + ' > .profile-icon');
      if (!spot) continue;
      const image = document.createElement('img');
      image.src = sceneArt(name); image.alt = ''; image.draggable = false;
      if (spot.namespaceURI === 'http://www.w3.org/2000/svg') {
        image.className = 'profile-icon sunday-menu-stamp';
        spot.replaceWith(image);
      } else {
        image.className = 'sunday-menu-img'; spot.classList.add('sunday-menu-stamp'); spot.replaceChildren(image);
      }
    }

    queueMicrotask(attachQuickRailObserver);
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card sunday-lasagna-card';
    card.setAttribute('role', 'button');
    card.tabIndex = 0;
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(picture('purse'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root: path, title: '加菲猫 · 千层面与周日懒人账本', extended: true,
    styles: [...layout.styles, 'layout.css', 'edition.css', 'home.css'],
    shell, catalogCard,
    preview: { home: path + 'home-preview.webp', ledger: sceneArt('ledger-desk'), manual: sceneArt('checkout-desk'),
      plans: path + 'assets/plan-calendar.webp', settings: sceneArt('account-desk'), picker: sceneArt('calendar') },
    previewScene(scene) {
      const title = document.getElementById('t2-dock-title-text');
      const detail = document.getElementById('t2-dock-sub');
      if (title) title.textContent = LedgerThemes.current() === id ? '当前使用中' : '周日条漫装扮';
      if (detail) detail.textContent = '收据剪贴簿 · 桌面加法机';
      const caption = document.getElementById('t2-scene-desc');
      if (!caption) return;
      caption.textContent = scenes[scene];
      if (scene === 'manual' && typeof window.LedgerNative?.auditionSundayReceipt === 'function') {
        const listen = document.createElement('button');
        listen.type = 'button'; listen.className = 'sunday-press-listen'; listen.textContent = '试听收据机';
        listen.onclick = () => { listen.textContent = window.LedgerNative.auditionSundayReceipt() || '试听收据机'; };
        caption.append(' ', listen);
      }
    },
    postedNotice(text) {
      const note = document.createDocumentFragment();
      const stamp = picture('reimburse');
      stamp.className = 'sunday-post-seal';
      note.append(stamp, document.createTextNode(text));
      return note;
    }
  });
}
