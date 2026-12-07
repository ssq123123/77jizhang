'use strict';

{
  const id = 'theme-tutu-pocket-jar';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const piece = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-tutu/' + name + '.webp';
  const navTabs = {
    home: 'nav-home',
    ledger: 'nav-ledger',
    plans: 'nav-plans',
    settings: 'nav-settings',
  };
  const profile = {
    'profile-assets-entry': 'budget', 'profile-recognition-entry': 'widget-voice',
    'profile-invite-entry': 'aa', 'profile-memory-lane': 'camera', backup: 'notebook',
    'profile-theme': 'pencil-pouch', 'profile-app-lock': 'privacy-lock', 'profile-privacy': 'privacy-lock',
    'profile-feedback': 'stamp', 'profile-about': 'garden-house'
  };
  const scenes = {
    home: '翻斗花园与零花钱罐', ledger: '练习本上的收支', manual: '小小收银台',
    plans: '星星心愿罐与缴费台历', settings: '我的花园手册', picker: '翻页月份台历'
  };
  const THIRD_CHIP_TEXT = '奖一朵省钱小红花！';

  function illustration(name, fromHome) {
    const img = document.createElement('img');
    img.src = fromHome ? homeArt(name) : piece(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    const third = chips[2];
    if (!third) return;
    const textSpan = third.querySelector('.hub-rail-face > span:last-child') || third.querySelector('.hub-rail-face > span');
    if (textSpan && textSpan.textContent !== THIRD_CHIP_TEXT) {
      textSpan.textContent = THIRD_CHIP_TEXT;
    }
    if (third.dataset.railQuery && third.dataset.railQuery !== '今年薯片玩具花了多少') {
      third.dataset.railQuery = '今年薯片玩具花了多少';
    }
  }

  let observedRail = null;
  let railObserver = null;

  function bindLiveQuickRail() {
    if (typeof document === 'undefined') return;
    const rail = document.getElementById('hub-quick-rail');
    if (!rail) return;
    if (window.LedgerThemes?.current?.() === id) {
      syncQuickRail(rail);
    }
    if (observedRail === rail && railObserver) return;
    if (railObserver) railObserver.disconnect();
    observedRail = rail;
    railObserver = new MutationObserver(() => {
      if (window.LedgerThemes?.current?.() !== id) return;
      syncQuickRail(rail);
    });
    railObserver.observe(rail, { childList: true, subtree: true, characterData: true });
  }

  function shell(pages, assets) {
    const fragment = document.createElement('template');
    fragment.innerHTML = layout.shell(pages, assets);
    const dom = fragment.content;
    const home = dom.getElementById('home');

    const header = document.createElement('div');
    header.className = 'tutu-courtyard-header';
    header.setAttribute('aria-hidden', 'true');
    home.prepend(header);

    const omniCopy = home.querySelector('.hub-omni-copy');
    if (omniCopy) {
      omniCopy.textContent = '搜账单 · 查功能 · 问「今年薯片玩具花了多少」';
    }

    const rail = home.querySelector('#hub-quick-rail');
    syncQuickRail(rail);

    const monthBudget = home.querySelector('#hub-month-budget');
    if (monthBudget) {
      monthBudget.dataset.steadyLabel = '乖巧懂事 · 小红花满格';
    }

    for (const tile of dom.querySelectorAll('#home .hub-service[data-service]')) {
      // Leave the separately refreshed reimbursement counter (#hub-reimburse-count) in its original slot.
      const first = tile.querySelector('.hub-icon')?.firstElementChild;
      if (first) first.replaceWith(illustration(tile.dataset.service, true));
    }

    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // The actual navigation SVG stays the origin for FluidMotion.
      const svg = button.querySelector('.nav-face > svg');
      const face = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      face.setAttribute('width', '64');
      face.setAttribute('height', '64');
      face.setAttribute('href', homeArt(isManual ? 'nav-manual' : navTabs[button.dataset.tab]));
      svg.replaceChildren(face);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!svg.nextElementSibling) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        } else {
          svg.nextElementSibling.textContent = '记一笔';
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, name] of Object.entries(profile)) {
      const slot = dom.getElementById(key)?.querySelector('.profile-icon');
      if (!slot) continue;
      const img = illustration(name, false);
      if (slot.localName === 'svg') {
        img.className = 'profile-icon tutu-profile-piece';
        slot.replaceWith(img);
      } else {
        slot.classList.add('tutu-profile-piece');
        slot.replaceChildren(img);
      }
    }

    dom.getElementById('t2-sticker-title').textContent = '练习本贴纸';
    dom.getElementById('t2-rp-change').textContent = '换贴纸 ›';
    dom.getElementById('t2-widget-skin-bar').setAttribute('aria-label', '桌面小组件外观');

    queueMicrotask(bindLiveQuickRail);
    setTimeout(bindLiveQuickRail, 0);
    return fragment.innerHTML;
  }

  if (typeof document !== 'undefined') {
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindLiveQuickRail, { once: true });
    } else {
      queueMicrotask(bindLiveQuickRail);
    }
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card tutu-pocket-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title: '动耳神功零花钱罐', extended: true, shell, catalogCard,
    styles: [...layout.styles, 'layout.css', 'workbook.css', 'garden.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[scene];
    },
    postedNotice(text) {
      const receipt = document.createDocumentFragment(), stamp = illustration('stamp', false);
      stamp.className = 'tutu-posted';
      receipt.append(stamp, document.createTextNode(text));
      return receipt;
    }
  });
}
