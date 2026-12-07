'use strict';

{
  const id = 'theme-32';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const lab = name => root + 'assets/home-lab/' + name + '.webp';
  const scenes = {home:'偷月亮萌宠实验室', ledger:'月相账册', manual:'金属键盘与蓝色记账键',
    plans:'攒钱偷月亮计划', settings:'实验室工具柜', picker:'账单月份选择'};
  function prop(name, source = object) {
    const img = document.createElement('img');
    img.src = source(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }
  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    for (const tile of tree.querySelectorAll('#home .hub-service[data-service]')) {
      tile.querySelector('.hub-icon').firstElementChild.replaceWith(prop(tile.dataset.service, lab));
    }
    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // The transition to manual entry measures the existing SVG, not the artwork.
      const face = tab.querySelector('.nav-face > svg');
      const img = document.createElementNS(face.namespaceURI, 'image');
      const manual = tab.id === 'manual-add';
      face.setAttribute('viewBox', manual ? '0 0 109 69' : '0 0 50 38');
      img.setAttribute('width', '100%');
      img.setAttribute('height', '100%');
      img.setAttribute('href', lab('nav-' + (manual ? 'manual' : tab.dataset.tab)));
      face.replaceChildren(img);
      if (manual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        face.after(label);
        tab.setAttribute('aria-label', label.textContent);
      } else if (tab.dataset.tab === 'ledger') {
        face.nextElementSibling.textContent = '明细';
        tab.setAttribute('aria-label', '明细');
      }
    }
    const icons = {'profile-assets-entry':'budget','profile-recognition-entry':'scope','profile-invite-entry':'gift',
      'profile-memory-lane':'journal','backup':'books','profile-theme':'gear','profile-app-lock':'home',
      'profile-privacy':'credit','profile-feedback':'reimburse','profile-about':'moon'};
    for (const [entry,name] of Object.entries(icons)) {
      const icon = tree.querySelector('#' + entry + ' > .profile-icon');
      icon.classList.add('lab32-tool');
      icon.replaceChildren(prop(name));
    }
    tree.querySelector('#plan-wishes-hub').textContent = '偷月亮计划 ›';
    tree.querySelector('#ws-title').dataset.listTitle = scenes.plans;
    return template.innerHTML;
  }
  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card lab32-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = '<div class="lab32-card-copy"><small>神偷奶爸 · 格鲁实验室</small><strong data-theme-title></strong><span><b data-theme-current hidden>当前使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(prop('budget'));
    return card;
  }
  function postedNotice(text) {
    const message = document.createDocumentFragment();
    const stamp = document.createElement('span');
    stamp.className = 'lab32-saved';
    stamp.append(prop('reimburse'), document.createTextNode(text));
    message.append(stamp);
    return message;
  }
  LedgerThemes.register({...layout, id, root, extended:true, title:'香蕉金库与偷月亮计划', shell, catalogCard, postedNotice,
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/geometry.css','foundation/moon-lab.css','foundation/home-lab.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(scene) {const caption = document.getElementById('t2-scene-desc'); if (caption) caption.textContent = scenes[scene];}
  });
}
