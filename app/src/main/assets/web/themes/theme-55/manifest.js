'use strict';

function yuzuOnsenBudgetPaint(tone, text, safe, spent) {
  const state = safe?.state;
  const hasDaily = safe?.configured === true && Number.isFinite(safe.todayRemainingCents) &&
    ['COMFORTABLE', 'TIGHT', 'TODAY_OVER', 'MONTH_EXHAUSTED'].includes(state);
  if (tone !== 'danger' && hasDaily && state === 'MONTH_EXHAUSTED') {
    tone = 'danger'; text = '可用池耗尽';
  } else if (tone === 'mint') {
    if (!hasDaily || !Number.isFinite(spent)) {
      tone = 'neutral'; text = '节奏待定';
    } else if (state === 'TODAY_OVER' || state === 'TIGHT') {
      tone = 'butter'; text = state === 'TIGHT' ? '接近红线' : '今日超额';
    } else {
      text = '情绪与节奏极稳';
    }
  }
  const art = tone === 'mint' ? 'onsen-home/capybara-tub.webp' :
    tone === 'neutral' ? 'objects/towel.webp' : 'objects/warning.webp';
  return {tone, text, art, hasDaily};
}

{
  const id = 'theme-55';
  const root = 'themes/' + id + '/';
  const layout = LedgerThemes.layout('theme-2');
  const object = name => root + 'assets/objects/' + name + '.webp';
  const homeArt = name => root + 'assets/onsen-home/' + name + '.webp';
  const navDims = {home:[246,231], ledger:[192,220], manual:[238,234], plans:[210,222], settings:[202,239]};
  const tools = {
    'profile-recognition-entry':'lens', 'profile-invite-entry':'gift', 'profile-memory-lane':'camera',
    'backup':'books', 'profile-theme':'pool', 'profile-app-lock':'lock', 'profile-privacy':'lock',
    'profile-feedback':'receipt', 'profile-about':'bathhouse'
  };
  const scenes = {home:'钱袋与待办', ledger:'温泉账簿', picker:'选择账单月份',
    manual:'记一笔与金额键盘', plans:'心愿储蓄与缴费', settings:'我的与主题装扮'};

  function figure(name, resolve = object) {
    const img = document.createElement('img');
    img.src = resolve(name);
    img.alt = '';
    img.draggable = false;
    return img;
  }

  let onsenObserver = null;
  function mountOnsenBudget() {
    const host = document.getElementById('hub-month-budget');
    if (!host) return;
    if (onsenObserver) onsenObserver.disconnect();
    function sync() {
      const unconf = host.querySelector('.hub-unconf-art');
      if (unconf && !unconf.getAttribute('src')?.endsWith('onsen-home/capybara-tub.webp')) {
        unconf.src = homeArt('capybara-tub');
      }
      const track = host.querySelector('.hub-ruler-track');
      const tag = host.querySelector('.hub-pin-tag');
      if (track && tag && !track.querySelector('.os-bamboo-water')) {
        const m = tag.textContent.match(/(\d+(?:\.\d+)?)%/);
        if (m) {
          const water = document.createElement('i');
          water.className = 'os-bamboo-water';
          water.setAttribute('aria-hidden', 'true');
          water.style.width = m[1] + '%';
          track.prepend(water);
        }
      }
    }
    sync();
    onsenObserver = new MutationObserver(sync);
    onsenObserver.observe(host, {childList: true});
  }

  function shell(pages, assets) {
    const frame = document.createElement('template');
    frame.innerHTML = layout.shell(pages, assets);
    const dom = frame.content;
    const copy = dom.querySelector('#hub-search .hub-omni-copy');
    if (copy) copy.textContent = '搜账单 · 查功能 · 问「今年泡汤旅行多少」';
    for (const button of dom.querySelectorAll('#home .hub-service')) {
      const prefix = button.closest('.hub-primary') ? 'pri-' : 'svc-';
      button.querySelector('.hub-icon').firstElementChild.replaceWith(figure(prefix + button.dataset.service, homeArt));
    }
    for (const button of dom.querySelectorAll('#primary-navigation .nav-item')) {
      // Keep the measured SVG for the existing navigation and manual-sheet transitions.
      const key = button.id === 'manual-add' ? 'manual' : button.dataset.tab;
      const [w, h] = navDims[key] || [78, 74];
      const svg = button.querySelector('.nav-face > svg');
      const image = document.createElementNS(svg.namespaceURI, 'image');
      image.setAttribute('href', homeArt('nav-' + key));
      image.setAttribute('width', String(w));
      image.setAttribute('height', String(h));
      svg.setAttribute('viewBox', `0 0 ${w} ${h}`);
      svg.replaceChildren(image);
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
    for (const [key, name] of Object.entries(tools)) {
      const spot = dom.querySelector('#' + key + ' > .profile-icon');
      if (spot) { spot.classList.add('onsen-piece'); spot.replaceChildren(figure(name)); }
    }
    queueMicrotask(mountOnsenBudget);
    return frame.innerHTML;
  }

  function catalogCard() {
    const card = document.createElement('article');
    card.tabIndex = 0;
    card.setAttribute('role', 'button');
    card.className = 'theme-card onsen55-card';
    card.innerHTML = '<div><strong data-theme-title></strong><span><b data-theme-vip hidden>VIP 专属</b><b data-theme-current hidden>当前使用中</b><b data-theme-available hidden>可用</b></span></div>';
    card.append(figure('pool'));
    return card;
  }

  function postedNotice(text) {
    const mark = figure('receipt');
    mark.className = 'onsen-receipt';
    const fragment = document.createDocumentFragment();
    fragment.append(mark, document.createTextNode(text));
    return fragment;
  }

  LedgerThemes.register({...layout, id, root, shell, extended:true, title:'柚子温泉佛系存钱池',
    styles:[...layout.styles, 'foundation/layout.css', 'foundation/onsen.css', 'foundation/onsen-home.css'], catalogCard, postedNotice,
    preview:Object.fromEntries(Object.keys(scenes).map(key => [key, root + 'previews/' + key + '.webp'])),
    previewScene(key) {
      const label = document.getElementById('t2-scene-desc');
      if (label) label.textContent = scenes[key];
    }
  });
}
