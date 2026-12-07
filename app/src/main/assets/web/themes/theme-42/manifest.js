'use strict';

{
  const id = 'theme-42';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = key => root + 'assets/objects/' + key + '.webp';
  const homeArt = key => root + 'assets/komorebi-home/' + key + '.webp';
  const sceneNames = {home:'首页与钱袋中枢', ledger:'账单明细', manual:'记一笔与陶瓷键盘', plans:'心愿与缴费计划', settings:'我的与主题装扮', picker:'账单月份选择'};
  const navDims = {home:[264,197], ledger:[212,223], manual:[214,202], plans:[212,206], settings:[200,183]};
  const profileArt = {
    'profile-recognition-entry':'subscriptions', 'profile-invite-entry':'gift',
    'profile-assets-entry':'budget', 'profile-memory-lane':'camera', backup:'scroll',
    'profile-theme':'cat', 'profile-app-lock':'iou', 'profile-privacy':'books',
    'profile-feedback':'teru', 'profile-about':'lantern'
  };

  function illustration(key, resolve = art) {
    const img = document.createElement('img');
    img.src = resolve(key);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  let budgetObserver = null;
  function mountKomorebiBudget() {
    const host = document.getElementById('hub-month-budget');
    if (!host) return;
    if (budgetObserver) budgetObserver.disconnect();
    function sync() {
      const clay = host.querySelector('.hub-clay-art');
      const duoSrc = homeArt('cockpit-duo');
      if (clay && !clay.getAttribute('src')?.endsWith('komorebi-home/cockpit-duo.webp')) {
        clay.src = duoSrc;
      }
      const unconf = host.querySelector('.hub-unconf-art');
      if (unconf && !unconf.getAttribute('src')?.endsWith('komorebi-home/pri-budget.webp')) {
        unconf.src = homeArt('pri-budget');
      }
      const track = host.querySelector('.hub-ruler-track');
      const tag = host.querySelector('.hub-pin-tag');
      if (track && tag && !track.querySelector('.km-stem-day')) {
        const m = tag.textContent.match(/(\d+(?:\.\d+)?)%/);
        if (m) {
          const stem = document.createElement('i');
          stem.className = 'km-stem-day';
          stem.setAttribute('aria-hidden', 'true');
          stem.style.width = m[1] + '%';
          track.prepend(stem);
        }
      }
    }
    sync();
    budgetObserver = new MutationObserver(sync);
    budgetObserver.observe(host, {childList: true});
  }

  function shell(pages, assets) {
    const tpl = document.createElement('template');
    tpl.innerHTML = layout.shell(pages, assets);
    const copy = tpl.content.querySelector('#hub-search .hub-omni-copy');
    if (copy) copy.textContent = '搜账单 · 查功能 · 问「今年七辻屋馒头多少」';
    for (const tile of tpl.content.querySelectorAll('#home .hub-service')) {
      // Replace the illustration, not the live reimbursement badge or the service button.
      const prefix = tile.closest('.hub-primary') ? 'pri-' : 'svc-';
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(illustration(prefix + tile.dataset.service, homeArt));
    }
    for (const button of tpl.content.querySelectorAll('#primary-navigation .nav-item')) {
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const [w, h] = navDims[key] || [76, 76];
      const svg = button.querySelector('.nav-face > svg');
      const mark = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      mark.setAttribute('width', String(w));
      mark.setAttribute('height', String(h));
      mark.setAttribute('href', homeArt('nav-' + key));
      svg.replaceChildren(mark);
      if (key === 'manual' && !button.querySelector('.nav-face > span')) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        svg.after(label);
      } else if (key === 'ledger') {
        const span = button.querySelector('.nav-face > span');
        if (span) span.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }
    for (const [key, motif] of Object.entries(profileArt)) {
      const icon = tpl.content.querySelector('#' + key + ' > .profile-icon');
      if (icon) {
        icon.classList.add('nyanko-profile-icon');
        icon.replaceChildren(illustration(motif));
      }
    }
    queueMicrotask(mountKomorebiBudget);
    return tpl.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card nyanko-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div><strong data-theme-title></strong><span class="nyanko-tags"><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(illustration('cat'));
    return card;
  }

  LedgerThemes.register({...layout, id, root, extended:true, title:'猫咪老师招财猫存钱罐',
    shell, catalogCard, styles:[...layout.styles, 'foundation/layout.css', 'foundation/komorebi.css', 'foundation/komorebi-home.css'],
    preview:Object.fromEntries(Object.keys(sceneNames).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const description = document.getElementById('t2-scene-desc');
      if (description) description.textContent = sceneNames[scene];
    }
  });
}
