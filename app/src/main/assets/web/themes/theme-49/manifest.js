'use strict';

{
  const id = 'theme-49';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const prop = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = key => root + 'assets/home-d20/' + key + '.webp';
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
  const tools = {
    'profile-recognition-entry': 'reimburse',
    'profile-invite-entry': 'gift',
    'profile-assets-entry': 'budget',
    'profile-memory-lane': 'gear',
    backup: 'books',
    'profile-theme': 'd20',
    'profile-app-lock': 'wishes',
    'profile-privacy': 'credit',
    'profile-feedback': 'subscriptions',
    'profile-about': 'inn',
  };
  const scenes = {
    home: '晨曦酒馆与钱袋中枢',
    ledger: '冒险账簿',
    manual: '记一笔与营地键盘',
    plans: '心愿与缴费计划',
    settings: '小队与装扮',
    picker: '选择账单月份',
  };

  function picture(key, srcFn = prop) {
    const img = document.createElement('img');
    img.src = srcFn(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function patchQuickRail(rail) {
    if (!rail) return;
    const specs = [
      { text: '灵动胶囊自动记' },
      { text: '微信账单导入' },
      { text: '今年咖啡开销', query: '今年咖啡花了多少' },
    ];
    const chips = rail.querySelectorAll('.hub-rail-chip');
    specs.forEach((spec, idx) => {
      const chip = chips[idx];
      if (!chip) return;
      const span = chip.querySelector('.hub-rail-face > span:last-child') || chip.querySelector('.hub-rail-face span');
      if (span && span.textContent !== spec.text) {
        span.textContent = spec.text;
      }
      if (spec.query && chip.getAttribute('data-rail-query') !== spec.query) {
        chip.setAttribute('data-rail-query', spec.query);
      }
    });
  }

  function bindQuickRailObserver() {
    if (document.documentElement.dataset.ledgerTheme !== id) return;
    const liveRail = document.getElementById('hub-quick-rail');
    if (!liveRail) return;
    patchQuickRail(liveRail);
    if (liveRail.dataset.d20Observed === '1') return;
    liveRail.dataset.d20Observed = '1';
    new MutationObserver(() => {
      if (document.documentElement.dataset.ledgerTheme === id) {
        patchQuickRail(liveRail);
      }
    }).observe(liveRail, { childList: true, subtree: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    const home = tree.querySelector('#home');

    if (home) {
      const dmHeader = document.createElement('div');
      dmHeader.className = 'd20-dm-header';
      dmHeader.setAttribute('aria-hidden', 'true');
      home.prepend(dmHeader);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「检定今年跑团聚餐多少」';
      }

      patchQuickRail(home.querySelector('#hub-quick-rail'));

      const monthBudget = home.querySelector('#hub-month-budget');
      if (monthBudget) {
        monthBudget.dataset.steadyLabel = '大成功·豁免超支';
      }

      for (const button of home.querySelectorAll('.hub-service[data-service]')) {
        const first = button.querySelector('.hub-icon > :first-child');
        if (first) {
          const art = picture(button.dataset.service, homeArt);
          art.width = 320;
          art.height = 320;
          first.replaceWith(art);
        }
      }
    }

    // FluidMotion uses the original navigation SVG as the transition origin.
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const isManual = button.id === 'manual-add';
      const img = document.createElementNS(svg.namespaceURI, 'image');
      if (isManual) {
        svg.setAttribute('viewBox', '0 0 600 250');
        img.setAttribute('width', '600');
        img.setAttribute('height', '250');
        img.setAttribute('href', homeArt('nav-manual'));
      } else {
        svg.setAttribute('viewBox', '0 0 64 64');
        img.setAttribute('width', '64');
        img.setAttribute('height', '64');
        img.setAttribute('href', homeArt(navIcons[button.dataset.tab]));
      }
      svg.replaceChildren(img);

      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else {
        const labelTxt = navLabels[button.dataset.tab];
        if (labelTxt) {
          button.setAttribute('aria-label', labelTxt);
          const span = button.querySelector('.nav-face > span');
          if (span) span.textContent = labelTxt;
        }
      }
    }

    for (const [entryId, key] of Object.entries(tools)) {
      const icon = tree.querySelector('#' + entryId + ' > .profile-icon');
      if (icon) {
        icon.classList.add('camp-item');
        icon.replaceChildren(picture(key, prop));
      }
    }

    queueMicrotask(bindQuickRailObserver);
    setTimeout(bindQuickRailObserver, 0);
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bindQuickRailObserver, { once: true });
    }

    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card camp49-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="camp49-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    const pair = document.createElement('div');
    pair.className = 'camp49-card-art';
    pair.append(picture('budget', prop), picture('d20', prop));
    card.append(pair);
    return card;
  }

  LedgerThemes.register({
    ...layout,
    root,
    id,
    extended: true,
    title: '二十面骰与咬手宝箱怪',
    shell,
    catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/camp.css', 'foundation/home-d20.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[key];
    },
  });
}
