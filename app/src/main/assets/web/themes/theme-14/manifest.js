'use strict';

{
  const id = 'theme-14', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const homeProp = name => root + 'assets/home-yard/' + name + '.webp';
  const captions = {
    home: '戴夫与金盏花的月度钱袋', ledger: '植物图鉴与收支明细', picker: '选择账单月份',
    manual: '种子分类和记账键盘', plans: '缴费计划与心愿储蓄', settings: '我的账本与装扮',
  };

  // Follow the controller's actual day percentage, not the collision-clamped tag position.
  customElements.define('marigold-wallet', class extends HTMLElement {
    connectedCallback() {
      const paint = () => {
        const tag = this.querySelector('.hub-pin-tag');
        if (tag) this.style.setProperty('--yard-month-elapsed', tag.textContent.match(/\d+%/)[0]);
      };
      this.observer = new MutationObserver(paint);
      this.observer.observe(this, {childList:true});
      paint();
    }
    disconnectedCallback() { this.observer.disconnect(); }
  });

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    for (const button of tree.querySelectorAll('#home .hub-service')) {
      const image = document.createElement('img');
      image.src = homeProp(button.dataset.service); image.alt = ''; image.draggable = false;
      button.querySelector('.hub-icon').firstElementChild.replaceWith(image);
      if (button.closest('.hub-primary')) button.prepend(button.querySelector('.hub-label'));
    }
    const stage = tree.querySelector('#hub-month-budget');
    const wallet = document.createElement('marigold-wallet');
    wallet.id = stage.id; wallet.className = stage.className;
    stage.replaceWith(wallet);
    const head = tree.querySelector('.hub-sticky-head'), crown = head.querySelector('.hub-crown');
    head.prepend(crown.querySelector('.hub-crown-title'));
    tree.querySelector('#hub-feed').after(crown);
    const tabs = {home:'home', ledger:'ledger', plans:'plans', settings:'settings'};
    for (const tab of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the actual SVG: the record-sheet opening transition measures its position.
      const svg = tab.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      svg.setAttribute('viewBox', '0 0 64 64');
      image.setAttribute('width', '64'); image.setAttribute('height', '64');
      image.setAttribute('href', homeProp('dock-' + (tab.id === 'manual-add' ? 'flower' : tabs[tab.dataset.tab])));
      svg.replaceChildren(image);
      if (tab.id === 'manual-add') {
        svg.insertAdjacentHTML('afterend','<span>记一笔</span>');
        tab.setAttribute('aria-label','记一笔');
      } else if (tab.dataset.tab === 'ledger') {
        tab.querySelector('.nav-face > span').textContent = '明细';
        tab.setAttribute('aria-label','账单明细');
      }
    }
    tree.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="marigold_yard" aria-pressed="false"><i class="t2-w-skin-dot yard-skin-dot" aria-hidden="true"></i><span>金盏花后院</span><em class="t2-w-skin-vip">VIP</em></button>');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card yard-catalog';
    card.tabIndex = 0; card.setAttribute('role', 'button');
    card.innerHTML = '<div class="yard-title"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><small>查看预览 ›</small></div><img alt="" loading="lazy" src="' + homeProp('dave') + '">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title:'植物大战僵尸 · 戴夫的后院金盏花', extended:true, shell, catalogCard,
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/yard.css', 'foundation/home-yard.css'],
    preview:Object.fromEntries(Object.keys(captions).map(scene => [scene, root + 'previews/' + scene + '.webp'])),
    previewScene(scene) {
      const caption = document.getElementById('t2-scene-desc');
      if (caption) caption.textContent = captions[scene];
    },
  });
}
