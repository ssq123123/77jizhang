'use strict';

{
  const id = 'theme-36', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const starryHome = name => root + 'assets/home-starry/' + name + '.webp';
  const nav = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };
  const captions = {
    home: '演出清单与月度钱袋', ledger: '票根账单明细', manual: '分类贴纸与调音台键盘',
    plans: '缴费日程与心愿信封', settings: '后台通行证与主题装扮', picker: '选择账单月份'
  };

  function sticker(name, fromHome = false) {
    const img = document.createElement('img');
    img.src = fromHome ? starryHome(name) : object(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const tree = frame.content;

    const home = tree.querySelector('#home');
    if (home) {
      const rig = document.createElement('div');
      rig.className = 'starry-stage-rig';
      rig.setAttribute('aria-hidden', 'true');
      home.prepend(rig);

      const omniCopy = home.querySelector('.hub-omni-copy');
      if (omniCopy) {
        omniCopy.textContent = '搜账单 · 查功能 · 问「今年琴弦与饮料多少」';
      }
    }

    for (const tile of tree.querySelectorAll('#home .hub-service')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(sticker(tile.dataset.service, true));
    }

    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // The SVG's measured box is also the real manual-entry transition origin.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const isManual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('href', starryHome(isManual ? 'nav-pick' : nav[button.dataset.tab]));
      image.setAttribute('width', '64');
      image.setAttribute('height', '64');
      svg.replaceChildren(image);
      if (isManual) {
        button.setAttribute('aria-label', '记一笔');
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        const label = svg.nextElementSibling;
        if (label) label.textContent = '明细';
      }
    }

    const props = { 'profile-assets-entry':'budget', 'profile-recognition-entry':'stats', 'profile-invite-entry':'aa',
      'profile-memory-lane':'calendar', backup:'books', 'profile-theme':'credit', 'profile-app-lock':'wishes',
      'profile-privacy':'budget', 'profile-feedback':'reimburse', 'profile-about':'venue' };
    for (const [key, prop] of Object.entries(props)) {
      const icon = tree.querySelector('#' + key + ' > .profile-icon');
      if (icon) { icon.classList.add('starry-sticker'); icon.replaceChildren(sticker(prop)); }
    }
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card starry-ticket-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="starry-ticket-copy"><small aria-hidden="true">STARRY · LIVE HOUSE</small><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('hitori'));
    return card;
  }

  LedgerThemes.register({ ...layout, id, title: '繁星打工与吃草省钱记', root, extended: true, shell, catalogCard,
    styles: [...layout.styles.filter(file => !file.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/starry.css', 'foundation/home-starry.css'],
    preview: Object.fromEntries(Object.keys(captions).map(key => [key, root + 'previews/' + key + '.webp'])),
    postedNotice(text) {
      const notice = document.createDocumentFragment(), stamp = sticker('aa');
      stamp.className = 'starry-receipt-stamp';
      notice.append(stamp, document.createTextNode(text));
      return notice;
    },
    previewScene(scene) { const description = document.getElementById('t2-scene-desc'); if (description) description.textContent = captions[scene]; }
  });
}
