'use strict';

{
  const id = 'theme-26', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const prop = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/vault-home/' + name + '.webp';
  const nav = {home:'home', ledger:'ledger', plans:'plans', settings:'jerry'};
  const scenes = {home:'杰瑞的奶酪金库', ledger:'曲奇账本', picker:'选择账单月份',
    manual:'黄油曲奇与芝士键盘', plans:'饼干日历与心愿储蓄', settings:'我的账本与装扮'};

  function sticker(name, resolve = prop) {
    const img = document.createElement('img');
    img.src = resolve(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    for (const tile of tree.querySelectorAll('#home :is(.hub-primary, .hub-services) .hub-service')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(sticker(tile.dataset.service, homeArt));
      if (tile.parentElement.matches('.hub-primary')) tile.prepend(tile.querySelector('.hub-label'));
    }
    const search = tree.querySelector('#hub-search');
    const parlor = document.createElement('div');
    parlor.className = 'cv-search-parlor';
    search.replaceWith(parlor);
    parlor.append(search);
    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // FluidMotion measures the live SVG, not the raster prop inside it.
      const svg = tab.querySelector('.nav-face > svg');
      const add = tab.id === 'manual-add';
      const w = add ? 73 : tab.dataset.tab === 'settings' ? 49 : 39;
      const h = add ? 65 : 39;
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('width', w);
      image.setAttribute('height', h);
      image.setAttribute('href', homeArt('nav-' + (add ? 'add' : nav[tab.dataset.tab])));
      svg.replaceChildren(image);
      if (add) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (tab.dataset.tab === 'ledger') {
        svg.nextElementSibling.textContent = '明细';
        tab.setAttribute('aria-label','明细');
      }
    }
    const tools = {'profile-recognition-entry':'books','profile-invite-entry':'gift','profile-memory-lane':'ledger',
      backup:'budget','profile-theme':'jerry','profile-app-lock':'home','profile-privacy':'credit',
      'profile-feedback':'reimburse','profile-about':'jerry','profile-assets-entry':'budget'};
    for (const [key, name] of Object.entries(tools)) {
      const slot = tree.querySelector('#' + key + ' > .profile-icon');
      if (slot) { slot.classList.add('cheese-profile-prop'); slot.replaceChildren(sticker(name)); }
    }
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card cheese-vault-catalog';
    card.tabIndex = 0;
    card.setAttribute('role','button');
    card.innerHTML = '<div class="cheese-card-copy"><small>猫和老鼠 · Tom &amp; Jerry</small><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(sticker('vault'));
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title:'杰瑞的奶酪金库', extended:true, shell, catalogCard,
    styles:[...layout.styles.filter(s => !s.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/cheese-vault.css', 'foundation/vault-home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(name => [name, root + 'previews/' + name + '.webp'])),
    previewScene(name) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = scenes[name];
    },
  });
}
