'use strict';

{
  const root = 'themes/theme-4/';
  const layout = LedgerThemes.layout('theme-2');
  const scenes = ['home', 'ledger', 'manual', 'plans', 'settings', 'picker'];
  const previews = Object.fromEntries(scenes.map(scene => [scene, root + 'previews/' + scene + '.webp']));
  const nook = root + 'assets/home-nook/';
  const navigation = {
    home:['home',73,61], ledger:['ledger',54,58], plans:['plans',55,59], settings:['profile',60,56]
  };
  const captions = {
    home: '晒太阳的三花猫、猫耳木柜与绳边钱袋', ledger: '收支明细与布艺分类图标',
    manual: '分类、金额和数字键盘', plans: '心愿储蓄与缴费计划',
    settings: '账户与本机装扮', picker: '账单月份选择'
  };

  function nookArt(name) {
    const img = document.createElement('img');
    img.src = nook + name + '.webp';
    img.alt = '';
    img.draggable = false;
    return img;
  }

  function shell(pages, assets) {
    // Work on an inert template: shared handlers, focus targets and live badges remain intact.
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const home = template.content.querySelector('#home');
    home.querySelector('.hub-omni-icon').replaceChildren(nookArt('search-paw'));
    for (const button of home.querySelectorAll('.hub-service[data-service]')) {
      button.querySelector('.hub-icon > :first-child').replaceWith(nookArt(button.dataset.service));
    }
    for (const button of template.content.querySelectorAll('#primary-navigation .nav-item')) {
      // The manual entry transition measures this SVG as its opening anchor.
      const glyph = button.querySelector('.nav-face > svg');
      const picture = document.createElementNS('http://www.w3.org/2000/svg', 'image');
      const [name, width, height] = navigation[button.dataset.tab] || ['add',101,68];
      glyph.setAttribute('viewBox', `0 0 ${width} ${height}`);
      picture.setAttribute('width', width);
      picture.setAttribute('height', height);
      picture.setAttribute('href', nook + 'nav-' + name + '.webp');
      glyph.replaceChildren(picture);
      if (button.id === 'manual-add') {
        glyph.insertAdjacentHTML('afterend', '<span>记一笔</span>');
      } else if (button.dataset.tab === 'ledger') {
        button.setAttribute('aria-label', '明细');
        button.querySelector('.nav-face > span').textContent = '明细';
      }
    }
    const skins = template.content.querySelector('#t2-widget-skin-bar');
    skins.insertAdjacentHTML('afterbegin', '<button type="button" class="t2-w-skin-pill" data-widget-skin="milky_cat" aria-pressed="false"><i class="t2-w-skin-dot is-milky" aria-hidden="true"></i><span>奶盖猫窝</span><em class="t2-w-skin-vip">VIP</em></button>');
    return template.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card milkcat-card';
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.innerHTML = `<div class="milkcat-swatch"><img src="${root}assets/objects/books.webp" alt=""></div>
      <div class="milkcat-copy"><strong data-theme-title></strong>
      <span class="milkcat-tags"><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span>
      <span class="milkcat-preview-link">预览主题 ›</span></div>`;
    return card;
  }

  function previewScene(scene) {
    const caption = document.getElementById('t2-scene-desc');
    if (caption) caption.textContent = captions[scene];
    const preference = document.getElementById('t2-dock-sub');
    if (preference) preference.textContent = '仅用于本设备';
  }

  LedgerThemes.register({
    ...layout, id: 'theme-4', title: '奶盖猫窝', root, extended: true, shell,
    styles: [...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'extended-surfaces.css', 'milky-cat.css', 'home.css'],
    preview: previews, catalogCard, previewScene
  });
}
