'use strict';

{
  const id = 'theme-15', root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const art = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/inn-home/' + name + '.webp';
  const scenes = {
    home: '同福客栈的钱袋与待办', ledger: '账册里的每一笔收支', picker: '翻阅账单月份',
    manual: '选分类，拨算盘记一笔', plans: '缴费簿与心愿罐', settings: '掌柜的账房',
  };

  function mountCoinCord() {
    const host = document.getElementById('hub-month-budget');
    // The shared budget renderer owns the exact day percentage. Its pin position
    // is clamped for label clearance, so use the displayed value, not that offset.
    function paint() {
      const tag = host.querySelector('.hub-pin-tag');
      if (!tag) return;
      const cord = document.createElement('i');
      cord.className = 'inn-month-cord';
      cord.setAttribute('aria-hidden','true');
      cord.style.width = tag.textContent.split(' ').pop();
      host.querySelector('.hub-ruler-track').prepend(cord);
    }
    paint();
    new MutationObserver(paint).observe(host,{childList:true});
  }

  function shell(pages, assets) {
    const template = document.createElement('template');
    template.innerHTML = layout.shell(pages, assets);
    const tree = template.content;
    tree.querySelector('#home .hub-search-zone').insertAdjacentHTML('afterbegin',
      '<div class="inn-frontage"><i class="inn-sign" role="img" aria-label="同福客栈"></i><i class="inn-lantern left" aria-hidden="true"></i><i class="inn-lantern right" aria-hidden="true"></i></div>');
    for (const button of tree.querySelectorAll('#home .hub-service')) {
      const image = document.createElement('img');
      image.src = homeArt((button.closest('.hub-primary') ? 'table-' : 'prop-') + button.dataset.service);
      image.alt = ''; image.draggable = false;
      button.querySelector('.hub-icon').firstElementChild.replaceWith(image);
    }
    const tabs = {home:[48,37], ledger:[33,36], manual:[52,56], plans:[35,36], settings:[52,34]};
    for (const button of tree.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the SVG: the manual-entry transition measures it as its origin.
      const key = button.dataset.tab || 'manual';
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      const [w,h] = tabs[key];
      svg.setAttribute('viewBox', '0 0 ' + w + ' ' + h);
      image.setAttribute('width',w); image.setAttribute('height',h);
      image.setAttribute('href',homeArt('nav-' + key));
      svg.replaceChildren(image);
      if (key === 'manual') svg.insertAdjacentHTML('afterend', '<span>记一笔</span>');
      if (key === 'ledger') {
        button.querySelector('.nav-face > span').textContent = '明细';
        button.setAttribute('aria-label','明细');
      }
    }
    tree.querySelector('#t2-widget-skin-bar').insertAdjacentHTML('beforeend',
      '<button type="button" class="t2-w-skin-pill" data-widget-skin="tongfu_inn" aria-pressed="false"><i class="t2-w-skin-dot inn-skin-dot" aria-hidden="true"></i><span>同福客栈</span><em class="t2-w-skin-vip">VIP</em></button>');
    queueMicrotask(mountCoinCord);
    return template.innerHTML;
  }

  const salary = bill => bill.direction === 'INCOME' && bill.category === '工资' && !bill.refund && !bill.reimburseOffsetBatchUid;

  function postedNotice(text, bill) {
    if (!salary(bill)) return text;
    return text === '已记一笔，可继续输入' ? '掌柜发月钱 · 工资已入账，可继续输入' : '掌柜发月钱 · 工资已入账';
  }

  function receipt(context) {
    const html = layout.components['app-render-record-page'](context);
    const {draft} = context;
    if (draft.state !== 'POSTED' || !salary(draft)) return html;
    return '<div class="inn-payday"><img alt="" src="' + art('payday') + '"><strong>掌柜发月钱</strong></div>' + html;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.className = 'theme-card inn-catalog'; card.tabIndex = 0; card.setAttribute('role','button');
    card.innerHTML = '<div class="inn-card-copy"><strong data-theme-title></strong><span><b data-theme-current hidden>使用中</b><b data-theme-vip hidden>VIP 专属</b><b data-theme-available hidden>可用</b></span><small>查看预览 ›</small></div><img alt="" loading="lazy" src="' + homeArt('keepers') + '">';
    return card;
  }

  LedgerThemes.register({
    ...layout, id, root, title:'同福客栈账房', extended:true, shell, catalogCard, postedNotice,
    components:{...layout.components, 'app-render-record-page':receipt,
      'home-over-budget-note':() => '<span class="inn-overdraw"><img alt="" src="' + art('worried') + '"><span>额滴神呐，二钱银子都不能再花咧！</span></span>'},
    styles:[...layout.styles.filter(path => !path.endsWith('/theme-tokens.css')), 'foundation/layout.css', 'foundation/inn.css', 'foundation/counter.css'],
    preview:Object.fromEntries(Object.keys(scenes).map(key => [key,root + 'previews/' + key + '.webp'])),
    previewScene(scene) {
      const desc = document.getElementById('t2-scene-desc');
      if (desc) desc.textContent = scenes[scene];
    },
  });
}

