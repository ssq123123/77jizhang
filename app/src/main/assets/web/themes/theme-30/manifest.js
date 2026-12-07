'use strict';

{
  const id = 'theme-30';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/mochi-home/' + name + '.webp';
  const homeSvg = name => root + 'assets/mochi-home/' + name + '.svg';
  const scenes = {
    home: '梦之泉与钱袋中枢',
    ledger: '星章手账收支明细',
    manual: '大福分类与麻薯键盘',
    plans: '许愿星与缴费计划',
    settings: '我的账本与装扮',
    picker: '选择账单月份',
  };

  function sticker(name, resolve = object) {
    const image = document.createElement('img');
    image.src = resolve(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function mountStarlightBeam() {
    const host = document.getElementById('hub-month-budget');
    if (!host) return;
    function paint() {
      const track = host.querySelector('.hub-ruler-track');
      const pin = host.querySelector('.hub-ruler-pin');
      const tag = host.querySelector('.hub-pin-tag');
      if (!track || (!pin && !tag)) return;
      let beam = track.querySelector('.k30-star-beam');
      if (!beam) {
        beam = document.createElement('i');
        beam.className = 'k30-star-beam';
        beam.setAttribute('aria-hidden', 'true');
        track.prepend(beam);
      }
      const pct = (pin && pin.style.left) ? pin.style.left : tag.textContent.trim().split(/\s+/).pop();
      beam.style.width = pct;
    }
    paint();
    new MutationObserver(paint).observe(host, { childList: true });
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const tree = frame.content;

    const searchIcon = tree.querySelector('#hub-search .hub-omni-icon');
    if (searchIcon) searchIcon.replaceChildren(sticker('wand', homeSvg));
    const searchCopy = tree.querySelector('#hub-search .hub-omni-copy');
    if (searchCopy) searchCopy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年蛋糕甜品多少」';

    for (const item of tree.querySelectorAll('#home .hub-service[data-service]')) {
      const prefix = item.closest('.hub-primary') ? 'primary-' : 'svc-';
      item.querySelector('.hub-icon').firstElementChild.replaceWith(sticker(prefix + item.dataset.service, homeArt));
    }

    const navSpecs = {
      home: ['nav-home', 227, 261],
      ledger: ['nav-ledger', 221, 210],
      manual: ['nav-manual', 251, 202],
      plans: ['nav-plans', 218, 216],
      settings: ['nav-settings', 216, 214],
    };
    for (const item of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion uses the actual SVG element as its transition origin.
      const key = item.id === 'manual-add' ? 'manual' : item.dataset.tab;
      const [file, w, h] = navSpecs[key] || ['nav-home', 220, 220];
      const svg = item.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      image.setAttribute('width', String(w));
      image.setAttribute('height', String(h));
      image.setAttribute('href', homeArt(file));
      svg.replaceChildren(image);
      if (key === 'manual') {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (key === 'ledger') {
        const label = item.querySelector('.nav-face > span');
        if (label) label.textContent = '明细';
        item.setAttribute('aria-label', '明细');
      }
    }

    const profile = {
      'profile-assets-entry': 'budget',
      'profile-recognition-entry': 'reimburse',
      'profile-invite-entry': 'gift',
      'profile-memory-lane': 'journal',
      backup: 'books',
      'profile-theme': 'gear',
      'profile-app-lock': 'credit',
      'profile-privacy': 'home',
      'profile-feedback': 'waddle',
      'profile-about': 'plus',
    };
    for (const [key, prop] of Object.entries(profile)) {
      const icon = tree.querySelector('#' + key + ' > .profile-icon');
      if (icon) {
        icon.classList.add('k30-prop');
        icon.replaceChildren(sticker(prop));
      }
    }

    queueMicrotask(mountStarlightBeam);
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card k30-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="k30-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('plus'));
    return card;
  }

  LedgerThemes.register({
    ...layout,
    id,
    root,
    extended: true,
    title: '噗噗噗麻薯吸金屋',
    shell,
    catalogCard,
    styles: [
      ...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')),
      'foundation/layout.css',
      'foundation/mochi.css',
      'foundation/mochi-home.css',
    ],
    preview: Object.fromEntries(Object.keys(scenes).map(s => [s, root + 'previews/' + s + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    },
  });
}
