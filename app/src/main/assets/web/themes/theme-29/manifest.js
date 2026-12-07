'use strict';

{
  const id = 'theme-29', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = file => root + 'assets/sakura-home/' + file;
  const scenes = {
    home: '小可的钱袋中枢', ledger: '收支手账', manual: '透明卡牌与宝石键盘',
    plans: '樱花日程本', settings: '我的手账与装扮', picker: '选择账单月份'
  };
  const navSpecs = {
    home: ['nav-home.webp', 277, 240],
    ledger: ['nav-ledger.webp', 183, 261],
    manual: ['nav-add.webp', 286, 219],
    plans: ['nav-plans.webp', 220, 231],
    settings: ['nav-settings.webp', 282, 179]
  };

  function sticker(name, resolve = art) {
    const image = document.createElement('img');
    image.src = resolve(name);
    image.alt = '';
    image.draggable = false;
    return image;
  }

  function mountWandPace() {
    const host = document.getElementById('hub-month-budget');
    if (!host || host.dataset.sjWandBound) return;
    host.dataset.sjWandBound = '1';
    const sync = () => {
      const tag = host.querySelector('.hub-pin-tag');
      const track = host.querySelector('.hub-ruler-track');
      if (!tag || !track) return;
      const pct = tag.textContent.trim().split(/\s+/).pop();
      if (pct && pct.endsWith('%')) track.style.setProperty('--sj-pace', pct);
    };
    sync();
    new MutationObserver(sync).observe(host, { childList: true });
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;

    const skyStage = document.createElement('div');
    skyStage.className = 'sj-sky-stage';
    skyStage.setAttribute('aria-hidden', 'true');
    tree.getElementById('home').prepend(skyStage);

    const omniIcon = tree.querySelector('#hub-search .hub-omni-icon');
    if (omniIcon) omniIcon.replaceChildren(sticker('star-key.svg', homeArt));

    tree.querySelector('#hub-search .hub-omni-copy').innerHTML =
      '搜账单 · 查<b>功能</b><span class="sj-query-example"> · 问「今年甜点花多少」</span>';

    for (const tile of tree.querySelectorAll('#home .hub-service')) {
      const isPrimary = tile.parentElement.matches('.hub-primary');
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(
        sticker((isPrimary ? 'tarot-' : 'svc-') + tile.dataset.service + '.webp', homeArt)
      );
    }

    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const key = tab.id === 'manual-add' ? 'manual' : tab.dataset.tab;
      const spec = navSpecs[key];
      if (!spec) continue;
      const [file, w, h] = spec;
      // FluidMotion measures this actual SVG when opening and closing manual entry.
      const svg = tab.querySelector('.nav-face > svg');
      svg.setAttribute('viewBox', '0 0 ' + w + ' ' + h);
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('width', String(w));
      image.setAttribute('height', String(h));
      image.setAttribute('href', homeArt(file));
      svg.replaceChildren(image);
      if (key === 'manual') {
        if (!svg.nextElementSibling) svg.insertAdjacentHTML('afterend', '<span>记一笔</span>');
      } else if (key === 'ledger') {
        if (svg.nextElementSibling) svg.nextElementSibling.textContent = '明细';
        tab.setAttribute('aria-label', '明细');
      }
    }

    const profile = {
      'profile-recognition-entry': 'reimburse', 'profile-invite-entry': 'gift',
      'profile-memory-lane': 'planner', backup: 'books', 'profile-theme': 'aa', 'profile-app-lock': 'credit',
      'profile-privacy': 'budget', 'profile-feedback': 'reimburse', 'profile-about': 'kero'
    };
    for (const [entry, name] of Object.entries(profile)) {
      const icon = tree.querySelector('#' + entry + ' > .profile-icon');
      if (icon) { icon.classList.add('sj-profile-icon'); icon.replaceChildren(sticker(name)); }
    }

    queueMicrotask(mountWandPace);
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card sj-catalog';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="sj-catalog-copy"><small>魔卡少女樱</small><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('pudding'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '梦之杖与库洛牌手账', shell, catalogCard,
    styles: [
      ...layout.styles.filter(p => !p.endsWith('/theme-tokens.css')),
      'foundation/layout.css',
      'foundation/sakura.css',
      'foundation/sakura-home.css'
    ],
    preview: Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[key];
    }
  });
}
