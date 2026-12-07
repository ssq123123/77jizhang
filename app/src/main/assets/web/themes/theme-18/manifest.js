'use strict';

{
  const id = 'theme-18', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/home/' + name + '.webp';
  const scenes = {
    home: '海拉鲁的月度钱袋', ledger: '石板账簿与收支明细', picker: '选择账单月份',
    manual: '卢比分类与石板键盘', plans: '缴费计划与心愿储蓄', settings: '我的账本与装扮',
  };
  const tabArt = { home: 'nav-home', ledger: 'nav-ledger', plans: 'nav-plans', settings: 'nav-settings' };

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    tree.querySelector('#hub-search .hub-omni-copy').textContent = '搜账单 · 查功能 · 问「今年料理食材多少」';
    for (const button of tree.querySelectorAll('#home .hub-service')) {
      const icon = document.createElement('img');
      icon.src = homeArt(button.dataset.service); icon.alt = ''; icon.draggable = false;
      button.querySelector('.hub-icon').firstElementChild.replaceWith(icon);
    }
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // The manual-entry morph uses this SVG as its source bounds.
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const face = svg.parentElement;
      const manual = button.id === 'manual-add';
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('href', homeArt(manual ? 'nav-add' : tabArt[button.dataset.tab]));
      image.setAttribute('width', '64'); image.setAttribute('height', '64');
      svg.replaceChildren(image);
      if (manual) {
        const label = document.createElement('span');
        label.textContent = '记一笔';
        label.setAttribute('aria-hidden', 'true');
        face.append(label);
        button.setAttribute('aria-label', '记一笔');
      } else if (button.dataset.tab === 'ledger') {
        face.lastElementChild.textContent = '明细';
        button.setAttribute('aria-label', '明细');
      }
    }
    tree.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="hyrule_rupees" aria-pressed="false"><i class="t2-w-skin-dot hyrule-dot" aria-hidden="true"></i><span>卢比钱袋</span><em class="t2-w-skin-vip">VIP</em></button>');
    for (const button of tree.querySelectorAll('#t2-widget-wallpaper button[data-pin-widget]')) {
      const image = document.createElement('img');
      image.alt = ''; image.className = 'hyrule-widget-image';
      button.append(image);
    }
    document.addEventListener('DOMContentLoaded', bindWidgetGallery, {once:true});
    return template.innerHTML;
  }

  function bindWidgetGallery() {
    const stage = document.getElementById('t2-widget-wallpaper');
    const error = document.createElement('div');
    error.className = 'hyrule-widget-error'; error.hidden = true; error.setAttribute('role', 'alert');
    const message = document.createElement('span'), retry = document.createElement('button');
    retry.type = 'button'; retry.textContent = '重试';
    error.append(message, retry); stage.append(error);
    let visible = false;
    function paint() {
      error.hidden = true;
      if (!visible || stage.dataset.previewSkin !== 'hyrule_rupees') return;
      const result = JSON.parse(LedgerNative.hyruleWidgetPreviews());
      if (!result.ok) {
        message.textContent = result.error; error.hidden = false; return;
      }
      for (const button of stage.querySelectorAll('[data-pin-widget]')) {
        button.querySelector('.hyrule-widget-image').src = result.images[button.dataset.pinWidget];
      }
    }
    retry.onclick = paint;
    new IntersectionObserver(([entry]) => { visible = entry.isIntersecting; paint(); }).observe(stage);
    new MutationObserver(paint).observe(stage, {attributes:true, attributeFilter:['data-preview-skin']});
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card hyrule-cover'; card.tabIndex = 0; card.setAttribute('role','button');
    card.innerHTML = '<div class="hyrule-cover-label"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><small>查看预览 ›</small></div><img src="' + art('hiding') + '" alt="" loading="lazy">';
    return card;
  }

  function postedNotice() {
    const fragment = document.createDocumentFragment();
    const discovery = document.createElement('span');
    discovery.className = 'hyrule-discovery'; discovery.setAttribute('aria-hidden', 'true');
    fragment.append(discovery, '呀哈哈！被你记下一笔啦！');
    return fragment;
  }

  LedgerThemes.register({
    ...layout, id, root, extended:true, title:'呀哈哈与卢比钱袋', shell, catalogCard, postedNotice,
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/hyrule.css', 'foundation/home.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(k => [k, root + 'previews/' + k + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    },
  });
}
