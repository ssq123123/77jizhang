'use strict';

{
  const id = 'theme-jade-bun-shop';
  const directory = 'themes/' + id + '/';
  const art = name => directory + 'assets/' + name + '.webp';
  const homeArt = name => directory + 'assets/home-jade/' + name + '.webp';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '桃林晨市',
    ledger: '面馆收支账簿',
    manual: '玉釉键盘与分类刻印',
    plans: '心愿储罐与缴费竹签',
    settings: '掌柜柜台',
    picker: '账簿月份签'
  };
  const profilePieces = {
    'profile-assets-entry': 'coffer', 'profile-recognition-entry': 'lens',
    'profile-invite-entry': 'parcel', 'profile-memory-lane': 'camera', backup: 'archive',
    'profile-theme': 'custom', 'profile-app-lock': 'privacy-lock', 'profile-privacy': 'privacy-lock',
    'profile-feedback': 'bell', 'profile-about': 'housing'
  };
  const navArtBoxes = {
    home: [170, 116], ledger: [152, 107], add: [177, 130],
    plans: [146, 106], settings: [150, 102]
  };

  function image(name) {
    const img = document.createElement('img');
    img.src = art(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function homeImage(name, cls = '') {
    const img = document.createElement('img');
    if (cls) img.className = cls;
    img.src = homeArt(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function syncJadeRail(rail) {
    if (!rail) return;
    // The first chip belongs to live tasks (pending claims, review, credit). Only retheme the third.
    const chip = rail.querySelector('.hub-rail-chip:nth-of-type(3)');
    if (!chip) return;
    chip.dataset.railQuery = '餐饮';
    const label = chip.querySelector('.hub-rail-face > span:last-child');
    if (label.textContent !== '祖传秘方·其实就是省钱') label.textContent = '祖传秘方·其实就是省钱';
  }

  function bindHomePresentation() {
    const bind = () => {
      const rail = document.querySelector('html[data-ledger-theme="theme-jade-bun-shop"] #hub-quick-rail');
      if (!rail || rail._jbRailObserver) return;
      syncJadeRail(rail);
      const obs = new MutationObserver(() => syncJadeRail(rail));
      obs.observe(rail, { childList: true });
      rail._jbRailObserver = obs;
      const budget = document.getElementById('hub-month-budget');
      const formatSpent = () => {
        // Shared planCurrency elides .00 on whole yuan; retain cents on this monetary line only.
        const value = budget.querySelector('.hub-story-row > span:first-child b');
        if (value && /^¥[\d,]+$/.test(value.textContent)) value.append('.00');
      };
      new MutationObserver(formatSpent).observe(budget, { childList: true });
      formatSpent();
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      queueMicrotask(bind);
    }
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const dom = template.content;
    const home = dom.querySelector('#home');

    if (home) {
      const scenery = document.createElement('div');
      scenery.className = 'jb-canopy';
      scenery.setAttribute('aria-hidden', 'true');
      // Shared sheets may paint before the last skin CSS arrives. Bind the original silk URL
      // to the document at mount, not relative to the sheet that later consumes --jb-fibre.
      const silkBinding = document.createElement('style');
      silkBinding.textContent = `
        @property --jb-silk-image {
          syntax: '<url>'; inherits: true; initial-value: url('${art('pearl-silk')}');
        }
        :root[data-ledger-theme="${id}"], :root[data-ledger-theme="${id}"] #first-use {
          --jb-silk-image: url('${art('pearl-silk')}');
          --jb-fibre: var(--jb-silk-image) center / 12rem auto repeat;
        }`;
      const market = homeImage('scene-header', 'jb-canopy-art');
      market.setAttribute('fetchpriority', 'high');
      scenery.append(silkBinding, market);
      home.prepend(scenery);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年包子面条餐饮多少」';
      }
      syncJadeRail(home.querySelector('#hub-quick-rail'));
      const motto = document.createElement('p');
      motto.className = 'jb-motto';
      motto.textContent = '和平谷包子铺扩建与厨具心愿 · 每一笼热气腾腾都是踏实结余';
      home.querySelector('#hub-feed').before(motto);
      const actions = home.querySelector('#hub-crown-actions');
      actions.prepend(home.querySelector('#hub-live-pill'));
      home.querySelector('#hub-feed').after(actions);
      home.querySelector('#hub-month-budget').dataset.steadyLabel = '气定神闲·食禄丰足';
    }

    for (const entry of dom.querySelectorAll('#home .hub-service')) {
      // Only the illustration is replaced; the live reimbursement badge sibling stays intact.
      const iconHost = entry.querySelector('.hub-icon');
      if (iconHost && iconHost.firstElementChild) {
        iconHost.firstElementChild.replaceWith(homeImage(entry.dataset.service));
      }
    }

    for (const entry of dom.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = entry.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = entry.id === 'manual-add';
      const tab = isManual ? 'add' : entry.dataset.tab;
      const [w, h] = navArtBoxes[tab];
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      svg.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      const sprite = document.createElementNS(svg.namespaceURI, 'image');
      sprite.setAttribute('href', homeArt('nav-' + tab));
      sprite.setAttribute('width', w);
      sprite.setAttribute('height', h);
      sprite.setAttribute('preserveAspectRatio', 'xMidYMax meet');
      svg.replaceChildren(sprite);
      if (isManual) {
        entry.setAttribute('aria-label', '记一笔');
        if (!entry.querySelector('.nav-face > span')) {
          const label = document.createElement('span');
          label.textContent = '记一笔';
          svg.after(label);
        }
      } else if (entry.dataset.tab === 'ledger') {
        entry.setAttribute('aria-label', '明细');
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
      }
    }

    for (const [key, piece] of Object.entries(profilePieces)) {
      const slot = dom.querySelector('#' + key + ' .profile-icon');
      if (slot) {
        slot.classList.add('jb-profile-piece');
        slot.replaceChildren(image('objects/' + piece));
      }
    }
    const haptics = dom.querySelector('.profile-haptics-row .profile-icon');
    if (haptics) {
      haptics.classList.add('jb-profile-piece');
      haptics.replaceChildren(image('objects/phone'));
    }

    bindHomePresentation();
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card jb-theme-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="jb-card-ink"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    const bun = image('bun-add');
    bun.loading = 'lazy';
    card.append(bun);
    return card;
  }

  LedgerThemes.register({
    ...layout, id, title: '翡翠包子铺', extended: true, shell, catalogCard,
    root: directory,
    styles: [...layout.styles, 'layout.css', 'surface-art.css', 'atelier.css', 'home.css', 'home-jade.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, directory + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const description = document.getElementById('t2-scene-desc');
      if (!description) return;
      description.textContent = scenes[scene];
      if (scene === 'manual' && typeof window.LedgerNative?.auditionJadeBunShop === 'function') {
        const listen = document.createElement('button');
        listen.type = 'button';
        listen.className = 'jb-audition';
        listen.textContent = '试听落印';
        listen.onclick = () => { listen.textContent = window.LedgerNative.auditionJadeBunShop() || '试听落印'; };
        description.append(listen);
      }
    },
    postedNotice(text) {
      const receipt = image('objects/stamp');
      receipt.className = 'jb-posted-seal';
      const message = document.createDocumentFragment();
      message.append(receipt, document.createTextNode(text));
      return message;
    }
  });
}
