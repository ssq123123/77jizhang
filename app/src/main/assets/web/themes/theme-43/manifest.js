'use strict';

{
  const id = 'theme-43';
  const root = 'themes/' + id + '/';
  const base = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home-hd/' + name + '.webp';
  const scenes = {
    home: '万事屋的钱袋中枢',
    ledger: '工作簿里的收支',
    manual: '记一笔与算式键盘',
    plans: '心愿与缴费计划',
    settings: '我的与装扮',
    picker: '选择账单月份',
  };
  const tools = {
    'profile-recognition-entry': 'reimburse',
    'profile-invite-entry': 'gift',
    'profile-assets-entry': 'budget',
    'profile-memory-lane': 'camera',
    backup: 'books',
    'profile-theme': 'clothing',
    'profile-app-lock': 'cooling',
    'profile-privacy': 'credit',
    'profile-feedback': 'phone',
    'profile-about': 'housing',
  };
  const railPresets = [
    { text: '灵动胶囊自动记', query: '灵动胶囊' },
    { text: '微信账单导入', query: '微信' },
    { text: '本月房租保卫战', query: '房租' },
  ];

  function sticker(name, resolver = art) {
    const img = document.createElement('img');
    img.alt = '';
    img.src = resolver(name);
    img.draggable = false;
    return img;
  }

  function patchYorozuyaQuickRail(rail) {
    if (!rail) return;
    const chips = rail.querySelectorAll('.hub-rail-chip');
    railPresets.forEach((preset, idx) => {
      const chip = chips[idx];
      if (!chip) return;
      if (preset.query && !chip.dataset.railAction && chip.dataset.railQuery !== preset.query) {
        chip.dataset.railQuery = preset.query;
      }
      const spans = chip.querySelectorAll('.hub-rail-face > span');
      const label = spans[spans.length - 1] || chip.querySelector('.hub-rail-face span') || chip.querySelector('span');
      if (label && label.textContent !== preset.text) {
        label.textContent = preset.text;
      }
    });
  }

  function mountYorozuyaHomeHooks() {
    const bind = () => {
      const rail = document.getElementById('hub-quick-rail');
      if (rail && !rail._yzRailObserver) {
        patchYorozuyaQuickRail(rail);
        const obs = new MutationObserver(() => patchYorozuyaQuickRail(rail));
        obs.observe(rail, { childList: true });
        rail._yzRailObserver = obs;
      }
    };
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', bind, { once: true });
    } else {
      bind();
    }
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = base.shell(pages, assets);
    const tree = template.content;

    const home = tree.querySelector('#home');
    if (home) {
      home.insertAdjacentHTML('afterbegin', '<div class="yz-street-banner" aria-hidden="true"></div>');
    }

    const searchCopy = tree.querySelector('#hub-search .hub-omni-copy');
    if (searchCopy) {
      searchCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年草莓牛奶多少」';
    }

    patchYorozuyaQuickRail(tree.querySelector('#hub-quick-rail'));

    const budgetHost = tree.querySelector('#hub-month-budget');
    if (budgetHost) {
      budgetHost.dataset.steadyLabel = '糖分充足 · 房租稳住';
    }

    for (const button of tree.querySelectorAll('#home .hub-service[data-service]')) {
      // Preserve #hub-reimburse-count.hub-badge by replacing only firstElementChild.
      const isPrimary = Boolean(button.closest('.hub-primary'));
      const prefix = isPrimary ? 'pri-' : 'svc-';
      const iconHost = button.querySelector('.hub-icon');
      if (iconHost && iconHost.firstElementChild) {
        iconHost.firstElementChild.replaceWith(sticker(prefix + button.dataset.service, homeArt));
      }
    }

    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      const prop = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 256 256');
      prop.setAttribute('width', '256');
      prop.setAttribute('height', '256');
      prop.setAttribute('href', homeArt('nav-' + key));
      // FluidMotion measures this SVG before morphing the actual add button.
      svg.replaceChildren(prop);

      if (key === 'manual') {
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
        button.setAttribute('aria-label', '记一笔');
      } else if (key === 'ledger') {
        const label = button.querySelector('.nav-face > span');
        if (label) label.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }

    for (const [entry, icon] of Object.entries(tools)) {
      const slot = tree.querySelector('#' + entry + ' > .profile-icon');
      if (slot) {
        slot.classList.add('yorozuya-tool');
        slot.replaceChildren(sticker(icon, art));
      }
    }

    queueMicrotask(mountYorozuyaHomeHooks);
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card yorozuya-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="yorozuya-card-copy"><strong data-theme-title></strong><div><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></div></div>';
    card.append(sticker('hero', art));
    return card;
  }

  LedgerThemes.register({
    ...base,
    id,
    root,
    title: '万事屋房租保卫战',
    extended: true,
    shell,
    catalogCard,
    styles: [
      ...base.styles,
      'foundation/layout.css',
      'foundation/yorozuya.css',
      'foundation/yorozuya-home.css',
    ],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[key];
    },
  });
}
