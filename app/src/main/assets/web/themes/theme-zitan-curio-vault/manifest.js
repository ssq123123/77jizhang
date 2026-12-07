'use strict';

{
  const id = 'theme-zitan-curio-vault';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = {
    home: '紫檀多宝格', ledger: '描金账册', manual: '汉白玉算案',
    plans: '白玉如意匣', settings: '金库私藏', picker: '象牙月份签',
  };
  const profileArt = {
    '#profile-assets-entry': 'objects/gold-cup', '#profile-recognition-entry': 'services/reimburse',
    '#profile-invite-entry': 'services/gift', '#profile-memory-lane': 'objects/camera',
    '#backup': 'services/budget', '#profile-theme': 'services/gear',
    '.profile-haptics-row': 'services/installment', '#profile-app-lock': 'services/credit',
    '#profile-privacy': 'services/aa', '#profile-feedback': 'services/subscriptions',
    '#profile-about': 'objects/pavilion',
  };
  const navSpecs = {
    home: [297, 191],
    ledger: [195, 240],
    manual: [218, 225],
    plans: [200, 267],
    settings: [250, 271],
  };

  function picture(path) {
    const img = document.createElement('img');
    img.src = root + 'assets/' + path + '.webp';
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function home(assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.pages.home(assets);
    const tree = tpl.content;

    const search = tree.querySelector('#hub-search');
    if (search) {
      const copy = search.querySelector('.hub-omni-copy');
      if (copy) copy.innerHTML = '搜账单 · 查<b>功能</b> · 问「今年御膳茶点多少」';
      const frieze = document.createElement('div');
      frieze.className = 'zt-search-frieze';
      search.replaceWith(frieze);
      frieze.append(search);
    }

    const primary = tree.querySelector('.hub-primary');
    if (primary) {
      primary.insertAdjacentHTML(
        'beforeend',
        '<div class="zt-cabinet-tassels" aria-hidden="true">'
          + '<i class="zt-tassel is-1"></i>'
          + '<i class="zt-tassel is-2"></i>'
          + '<i class="zt-tassel is-3"></i>'
          + '</div>'
      );
    }

    for (const button of tree.querySelectorAll('.hub-service[data-service]')) {
      // Preserve #hub-reimburse-count.hub-badge by replacing only firstElementChild.
      const isPrimary = Boolean(button.closest('.hub-primary'));
      const prefix = isPrimary ? 'zitan-home/primary-' : 'zitan-home/svc-';
      button.querySelector('.hub-icon').firstElementChild.replaceWith(picture(prefix + button.dataset.service));
    }

    const budgetHost = tree.querySelector('#hub-month-budget');
    if (budgetHost) {
      budgetHost.dataset.steadyLabel = '节奏极稳';
    }

    return tpl.innerHTML;
  }

  function settings(assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.pages.settings(assets);
    for (const [selector, art] of Object.entries(profileArt)) {
      const icon = tpl.content.querySelector(selector + ' > .profile-icon');
      if (icon) {
        icon.classList.add('zt-curio');
        icon.replaceChildren(picture(art));
      }
    }
    return tpl.innerHTML;
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const tree = tpl.content;

    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const [w, h] = navSpecs[key] || [72, 72];
      const svg = button.querySelector('.nav-face > svg');
      if (!svg) continue;
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('width', String(w));
      image.setAttribute('height', String(h));
      image.setAttribute('href', root + 'assets/zitan-home/nav-' + key + '.webp');
      svg.replaceChildren(image);

      if (key === 'manual') {
        if (!button.querySelector('.nav-face > span')) {
          const span = document.createElement('span');
          span.textContent = '记一笔';
          svg.after(span);
        }
      } else if (key === 'ledger') {
        const label = button.querySelector('.nav-face > span');
        if (label) label.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }

    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card zt-vault-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="zt-catalog-copy"><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(picture('objects/gold-cup'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, extended: true, title: '紫檀多宝格 · 朕的小金库',
    shell,
    pages: {...layout.pages, home, settings},
    styles: [...layout.styles, 'theme-two-layout.css', 'cabinet.css', 'home.css'],
    catalogCard,
    preview: Object.fromEntries(Object.keys(scenes).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = scenes[scene];
    },
    postedNotice(text) {
      // Called by the shared submit controller only after native.save returned ok.
      const notice = document.createDocumentFragment();
      const seal = document.createElement('span');
      seal.className = 'zt-posted-seal';
      seal.setAttribute('aria-hidden', 'true');
      seal.textContent = '知道了';
      notice.append(seal, document.createTextNode(text));
      return notice;
    },
  });
}
