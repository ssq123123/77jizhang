'use strict';

{
  const id = 'theme-48';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = key => root + 'assets/fjord-home/' + key + '.webp';
  const scenes = {
    home: '阿伦黛尔港口与夏日基金',
    ledger: '收支账单',
    manual: '记一笔与冰晶键盘',
    plans: '心愿与缴费计划',
    settings: '我的账本与装扮',
    picker: '账单月份',
  };
  const tools = {
    'profile-recognition-entry': 'reimburse',
    'profile-invite-entry': 'gift',
    'profile-assets-entry': 'budget',
    'profile-memory-lane': 'calendar',
    backup: 'books',
    'profile-theme': 'plus',
    'profile-app-lock': 'gear',
    'profile-privacy': 'credit',
    'profile-feedback': 'journal',
    'profile-about': 'gate',
  };

  function prop(key, resolve = object) {
    const img = document.createElement('img');
    img.alt = '';
    img.src = resolve(key);
    img.draggable = false;
    return img;
  }

  function mountSunCrystalBeam() {
    const host = document.getElementById('hub-month-budget');
    if (!host) return;
    function paint() {
      const track = host.querySelector('.hub-ruler-track');
      const tag = host.querySelector('.hub-pin-tag');
      if (!track || !tag) return;
      let beam = track.querySelector('.fjord-sun-beam');
      if (!beam) {
        beam = document.createElement('i');
        beam.className = 'fjord-sun-beam';
        beam.setAttribute('aria-hidden', 'true');
        track.prepend(beam);
      }
      beam.style.width = tag.textContent.trim().split(/\s+/).pop();
    }
    paint();
    new MutationObserver(paint).observe(host, { childList: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;

    const search = tree.querySelector('#hub-search');
    if (search) {
      const copy = search.querySelector('.hub-omni-copy');
      if (copy) copy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年夏日旅行多少」';
      const wrap = document.createElement('div');
      wrap.className = 'fjord-search-wrap';
      search.replaceWith(wrap);
      wrap.append(search);
      wrap.insertAdjacentHTML(
        'beforeend',
        '<i class="fjord-icicle is-left" aria-hidden="true"></i><i class="fjord-icicle is-right" aria-hidden="true"></i>'
      );
    }

    for (const button of tree.querySelectorAll('#home .hub-service[data-service]')) {
      const prefix = button.closest('.hub-primary') ? 'primary-' : 'svc-';
      button.querySelector('.hub-icon').firstElementChild.replaceWith(prop(prefix + button.dataset.service, homeArt));
    }

    // Keep the original SVG anchor for FluidMotion navigation origin measurement.
    const navSpecs = {
      home: ['nav-home', 230, 262],
      ledger: ['nav-ledger', 229, 258],
      manual: ['nav-manual', 231, 257],
      plans: ['nav-plans', 240, 241],
      settings: ['nav-settings', 205, 281],
    };
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const [file, w, h] = navSpecs[key] || ['nav-home', 230, 260];
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('width', String(w));
      image.setAttribute('height', String(h));
      image.setAttribute('href', homeArt(file));
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      svg.replaceChildren(image);
      if (key === 'manual') {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (key === 'ledger') {
        const label = button.querySelector('.nav-face > span');
        if (label) label.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }

    for (const [key, art] of Object.entries(tools)) {
      const icon = tree.querySelector('#' + key + ' > .profile-icon');
      if (icon) {
        icon.classList.add('fjord-prop');
        icon.replaceChildren(prop(art));
      }
    }

    queueMicrotask(mountSunCrystalBeam);
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card fjord-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="fjord-card-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(prop('hero'));
    return card;
  }

  LedgerThemes.register({
    ...layout,
    id,
    root,
    title: '雪宝的夏日基金与魔法冰晶',
    extended: true,
    shell,
    catalogCard,
    styles: [...layout.styles, 'foundation/layout.css', 'foundation/fjord.css', 'foundation/fjord-home.css'],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const note = document.getElementById('t2-scene-desc');
      if (note) note.textContent = scenes[key];
    },
  });
}
