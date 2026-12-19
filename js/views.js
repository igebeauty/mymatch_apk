window.SUNSIGNS = window.SUNSIGNS || {};

(function () {
  function esc(str) {
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function closest(target, selector) {
    if (!target) return null;
    if (typeof target.closest === 'function') return target.closest(selector);
    if (target.parentElement && typeof target.parentElement.closest === 'function') {
      return target.parentElement.closest(selector);
    }
    return null;
  }

  var SVG = {
    left: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="m15 18-6-6 6-6"/></svg>',
    right: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="m9 18 6-6-6-6"/></svg>',
    plus: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/><path d="M12 5v14"/></svg>',
    minus: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/></svg>',
    arrowRight: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/><path d="m12 5 7 7-7 7"/></svg>',
    back: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="m12 19-7-7 7-7"/><path d="M19 12H5"/></svg>',
    wheel: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="2.5"/><path d="M12 3v6.5"/><path d="M12 14.5V21"/></svg>',
    heart: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>',
  };

  function isComplementaryElement(a, b) {
    return (
      (a === 'fire' && b === 'air') ||
      (a === 'air' && b === 'fire') ||
      (a === 'earth' && b === 'water') ||
      (a === 'water' && b === 'earth')
    );
  }

  function computeMatchPercent(S, mySignId, partnerId) {
    var myDef = S.SIGNS[mySignId];
    var pDef = S.SIGNS[partnerId];
    if (!myDef || !pDef) return 75;

    var rank = myDef.bestMatches ? myDef.bestMatches.indexOf(partnerId) : -1;
    var sameEl = myDef.element === pDef.element;
    var compEl = isComplementaryElement(myDef.element, pDef.element);

    if (rank === 0) return sameEl ? 98 : compEl ? 96 : 95;
    if (rank === 1) return sameEl ? 94 : compEl ? 93 : 92;
    if (rank === 2) return sameEl ? 91 : compEl ? 90 : 89;
    if (mySignId === partnerId) return 85;
    if (sameEl) return 87;
    if (compEl) return 81;
    return 74;
  }

  function buildCompatRingHtml(percent) {
    var r = 19;
    var circ = 2 * Math.PI * r;
    var offset = circ * (1 - percent / 100);
    return (
      '<div class="compat-ring" aria-label="' +
      percent +
      '%">' +
      '<svg viewBox="0 0 48 48" aria-hidden="true">' +
      '<circle class="compat-ring-track" cx="24" cy="24" r="' +
      r +
      '"/>' +
      '<circle class="compat-ring-fill" cx="24" cy="24" r="' +
      r +
      '" stroke-dasharray="' +
      circ.toFixed(2) +
      '" stroke-dashoffset="' +
      offset.toFixed(2) +
      '"/>' +
      '</svg>' +
      '<span class="compat-ring-value tabular-nums">' +
      percent +
      '%</span>' +
      '</div>'
    );
  }

  function buildSignStripHtml(lang, currentSign) {
    var S = window.SUNSIGNS;
    var ORDER = S.SIGN_ORDER;
    var idx = Math.max(0, ORDER.indexOf(currentSign));
    var prevSign = ORDER[(idx - 1 + ORDER.length) % ORDER.length];
    var nextSign = ORDER[(idx + 1) % ORDER.length];
    var prevName = S.getSignCopy(lang, prevSign).name;
    var nextName = S.getSignCopy(lang, nextSign).name;

    var tabsHtml = ORDER.map(function (id) {
      var def = S.SIGNS[id];
      var copy = S.getSignCopy(lang, id);
      var active = id === currentSign;
      return (
        '<button type="button" role="tab" aria-selected="' +
        (active ? 'true' : 'false') +
        '" class="sign-strip-tab' +
        (active ? ' active' : '') +
        '" data-strip-sign="' +
        esc(id) +
        '">' +
        '<img src="' +
        esc(def.icon) +
        '" alt="" />' +
        '<span>' +
        esc(copy.name) +
        '</span>' +
        '</button>'
      );
    }).join('');

    return (
      '<div class="sign-strip-wrap">' +
      '<div class="sign-strip-bar">' +
      '<button type="button" class="strip-nav-btn" data-strip-sign="' +
      esc(prevSign) +
      '" aria-label="' +
      esc(prevName) +
      '" title="' +
      esc(prevName) +
      '">' +
      SVG.left +
      '</button>' +
      '<div class="sign-strip-list" role="tablist" aria-label="Zodiac signs">' +
      tabsHtml +
      '</div>' +
      '<button type="button" class="strip-nav-btn" data-strip-sign="' +
      esc(nextSign) +
      '" aria-label="' +
      esc(nextName) +
      '" title="' +
      esc(nextName) +
      '">' +
      SVG.right +
      '</button>' +
      '</div>' +
      '</div>'
    );
  }

  function centerActiveTab(pageEl, prevScrollLeft, smooth) {
    var list = pageEl.querySelector('.sign-strip-list');
    var activeTab = pageEl.querySelector('.sign-strip-tab.active');
    if (!list || !activeTab) return;

    if (typeof prevScrollLeft === 'number') {
      list.scrollLeft = prevScrollLeft;
    }

    var align = function () {
      var listRect = list.getBoundingClientRect();
      var tabRect = activeTab.getBoundingClientRect();
      if (!listRect.width || !tabRect.width) return;
      var delta = tabRect.left + tabRect.width / 2 - (listRect.left + listRect.width / 2);
      if (Math.abs(delta) < 1) return;
      if (typeof list.scrollBy === 'function') {
        try {
          list.scrollBy({ left: delta, behavior: smooth ? 'smooth' : 'auto' });
        } catch (err) {
          list.scrollLeft += delta;
        }
      } else {
        list.scrollLeft += delta;
      }
    };

    if (smooth && typeof window.requestAnimationFrame === 'function') {
      window.requestAnimationFrame(align);
    } else {
      align();
    }
  }

  function wireSignStrip(pageEl, prevScrollLeft, onSelect) {
    var hasPrev = typeof prevScrollLeft === 'number';
    centerActiveTab(pageEl, prevScrollLeft, hasPrev);

    pageEl.addEventListener('click', function (e) {
      var btn = closest(e.target, '[data-strip-sign]');
      if (btn) {
        onSelect(btn.getAttribute('data-strip-sign'));
      }
    });
  }

  function buildTraitsHtml(posList, negList, ui) {
    var posItems = posList
      .map(function (t) {
        return (
          '<li class="trait-item">' +
          '<span class="trait-badge pos">' +
          SVG.plus +
          '</span>' +
          '<span>' +
          esc(t) +
          '</span>' +
          '</li>'
        );
      })
      .join('');

    var negItems = negList
      .map(function (t) {
        return (
          '<li class="trait-item">' +
          '<span class="trait-badge neg">' +
          SVG.minus +
          '</span>' +
          '<span>' +
          esc(t) +
          '</span>' +
          '</li>'
        );
      })
      .join('');

    return (
      '<div class="traits-grid">' +
      '<div class="trait-col">' +
      '<div class="trait-group-label pos">' +
      esc(ui.positiveTraitsLabel) +
      '</div>' +
      '<ul class="trait-list">' +
      posItems +
      '</ul>' +
      '</div>' +
      '<div class="trait-col">' +
      '<div class="trait-group-label neg">' +
      esc(ui.negativeTraitsLabel) +
      '</div>' +
      '<ul class="trait-list">' +
      negItems +
      '</ul>' +
      '</div>' +
      '</div>'
    );
  }

  // Page 2: Selected Sign -> Tinder-Inspired Partner Match Discovery
  window.SUNSIGNS.renderMatchesView = function (container, state, actions) {
    var S = window.SUNSIGNS;
    var signId = state.route.sign;
    var lang = state.lang;
    var ui = S.getUI(lang);
    var def = S.SIGNS[signId];
    var copy = S.getSignCopy(lang, signId);
    var birthRange = S.formatDateRange(lang, def.birthStart, def.birthEnd, false);

    var matchCardsHtml = def.bestMatches
      .map(function (partnerId, idx) {
        var pDef = S.SIGNS[partnerId];
        var pCopy = S.getSignCopy(lang, partnerId);
        var pRange = S.formatDateRange(lang, pDef.birthStart, pDef.birthEnd, true);
        var reading = S.getPairingReading(lang, signId, partnerId);
        var percent = computeMatchPercent(S, signId, partnerId);

        return (
          '<article class="dating-card match-card' +
          (idx === 0 ? ' is-primary-match' : '') +
          '" data-open-partner="' +
          esc(partnerId) +
          '">' +
          '<div class="match-card-visual">' +
          '<div class="match-card-top-row">' +
          '<div class="match-card-kicker tabular-nums">' +
          '<span>0' +
          (idx + 1) +
          '. ' +
          esc(ui.topMatchLabel) +
          '</span>' +
          '</div>' +
          buildCompatRingHtml(percent) +
          '</div>' +
          '<button type="button" class="match-icon-btn" data-open-partner="' +
          esc(partnerId) +
          '" aria-label="' +
          esc(pCopy.name + ' \u2014 ' + ui.moreInfo) +
          '">' +
          '<span class="match-icon-halo">' +
          '<img src="' +
          esc(pDef.icon) +
          '" alt="' +
          esc(pCopy.name) +
          '" />' +
          '</span>' +
          '</button>' +
          '</div>' +
          '<div class="match-card-body">' +
          '<div class="match-name-row">' +
          '<h3 class="match-sign-name">' +
          esc(pCopy.name) +
          '</h3>' +
          '<span class="match-element-text">' +
          esc(ui.elements[pDef.element]) +
          '</span>' +
          '</div>' +
          '<div class="match-sign-dates tabular-nums">' +
          esc(pRange) +
          ' <span aria-hidden="true">\u00b7</span> ' +
          esc(pCopy.planet) +
          '</div>' +
          '<p class="match-short-why">' +
          esc(reading.shortWhy) +
          '</p>' +
          '<div class="match-meter" aria-hidden="true">' +
          '<div class="match-meter-fill" style="width:' +
          percent +
          '%"></div>' +
          '</div>' +
          '<button type="button" class="match-more-btn" data-open-partner="' +
          esc(partnerId) +
          '">' +
          '<span>' +
          esc(ui.moreInfo) +
          '</span>' +
          SVG.arrowRight +
          '</button>' +
          '</div>' +
          '</article>'
        );
      })
      .join('');

    var otherSignsHtml = S.SIGN_ORDER.map(function (otherId) {
      var oDef = S.SIGNS[otherId];
      var oCopy = S.getSignCopy(lang, otherId);
      var isTop = def.bestMatches.indexOf(otherId) !== -1;
      return (
        '<button type="button" class="other-sign-btn' +
        (isTop ? ' is-top' : '') +
        '" data-open-partner="' +
        esc(otherId) +
        '" title="' +
        esc(oCopy.name) +
        '" aria-label="' +
        esc(oCopy.name) +
        '">' +
        '<img src="' +
        esc(oDef.icon) +
        '" alt="' +
        esc(oCopy.name) +
        '" />' +
        '<span>' +
        esc(oCopy.name) +
        '</span>' +
        '</button>'
      );
    }).join('');

    var pageEl = document.createElement('div');
    pageEl.className = 'detail-page';
    pageEl.innerHTML =
      buildSignStripHtml(lang, signId) +
      '<header class="dating-card profile-hero-card">' +
      '<div class="detail-icon-wrap"><img src="' +
      esc(def.icon) +
      '" alt="' +
      esc(copy.name) +
      '" /></div>' +
      '<div class="profile-hero-body">' +
      '<h1 class="detail-title">' +
      esc(copy.name) +
      '</h1>' +
      '<div class="detail-meta tabular-nums">' +
      '<span class="detail-role-tag">' +
      esc(copy.archetype) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(birthRange) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(ui.elements[def.element]) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(copy.planet) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(ui.qualities[def.quality]) +
      '</span>' +
      '</div>' +
      '<p class="detail-essence">' +
      esc(copy.loveEssence) +
      '</p>' +
      '</div>' +
      '</header>' +
      '<section class="matches-section">' +
      '<div class="section-intro">' +
      '<h2 class="section-heading">' +
      esc(ui.bestMatchesTitle) +
      '</h2>' +
      '<p class="section-sub">' +
      esc(ui.bestMatchesLead) +
      '</p>' +
      '</div>' +
      '<div class="matches-grid">' +
      matchCardsHtml +
      '</div>' +
      '</section>' +
      '<section class="dating-card curious-card">' +
      '<div class="curious-header">' +
      '<h3 class="curious-title">' +
      esc(ui.alsoCurious) +
      '</h3>' +
      '<p class="curious-sub">' +
      esc(ui.alsoCuriousSub) +
      '</p>' +
      '</div>' +
      '<div class="other-signs-grid">' +
      otherSignsHtml +
      '</div>' +
      '</section>' +
      '<div class="single-nav-row">' +
      '<button type="button" class="nav-btn-home" data-home>' +
      SVG.wheel +
      '<span>' +
      esc(ui.backToWheel) +
      '</span>' +
      '</button>' +
      '</div>';

    pageEl.addEventListener('click', function (e) {
      var partnerBtn = closest(e.target, '[data-open-partner]');
      if (partnerBtn) {
        actions.navigateTo({
          page: 'partner',
          sign: signId,
          partner: partnerBtn.getAttribute('data-open-partner'),
        });
        return;
      }
      if (closest(e.target, '[data-home]')) {
        actions.backToSelector();
      }
    });

    container.appendChild(pageEl);

    wireSignStrip(pageEl, state.stripScrollLeft, function (s) {
      actions.navigateTo({ page: 'matches', sign: s }, { preserveStrip: true });
    });
  };

  // Page 3: Partner Sign Detail -> Why It's a Good Match + 5 Positive & 5 Negative Traits + Partner's 3 Top Matches
  window.SUNSIGNS.renderPartnerView = function (container, state, actions) {
    var S = window.SUNSIGNS;
    var mySignId = state.route.sign;
    var partnerId = state.route.partner || S.SIGNS[mySignId].bestMatches[0];
    var lang = state.lang;
    var ui = S.getUI(lang);

    var myDef = S.SIGNS[mySignId];
    var myCopy = S.getSignCopy(lang, mySignId);
    var pDef = S.SIGNS[partnerId];
    var pCopy = S.getSignCopy(lang, partnerId);

    var reading = S.getPairingReading(lang, mySignId, partnerId);
    var birthRange = S.formatDateRange(lang, pDef.birthStart, pDef.birthEnd, false);
    var pairPercent = computeMatchPercent(S, mySignId, partnerId);

    var whyTitle = ui.whyGoodMatchTitle
      .replace('{mySign}', myCopy.name)
      .replace('{partnerSign}', pCopy.name);
    var loveTitle = ui.loveEssenceTitle.replace('{partnerSign}', pCopy.name);
    var traitsTitle = ui.traitsTitle.replace('{partnerSign}', pCopy.name);
    var partnerTopTitle = ui.partnerTopMatchesTitle.replace('{partnerSign}', pCopy.name);

    var partnerTopMatchesHtml = pDef.bestMatches
      .map(function (thirdId) {
        var tDef = S.SIGNS[thirdId];
        var tCopy = S.getSignCopy(lang, thirdId);
        var tPct = computeMatchPercent(S, partnerId, thirdId);
        return (
          '<button type="button" class="partner-top3-btn" data-open-third-match="' +
          esc(thirdId) +
          '" title="' +
          esc(pCopy.name + ' & ' + tCopy.name) +
          '" aria-label="' +
          esc(pCopy.name + ' & ' + tCopy.name) +
          '">' +
          '<span class="partner-top3-halo">' +
          '<img src="' +
          esc(tDef.icon) +
          '" alt="' +
          esc(tCopy.name) +
          '" />' +
          '</span>' +
          '<span class="partner-top3-name">' +
          esc(tCopy.name) +
          '</span>' +
          '<span class="partner-top3-score tabular-nums">' +
          tPct +
          '%</span>' +
          '</button>'
        );
      })
      .join('');

    var pageEl = document.createElement('div');
    pageEl.className = 'detail-page';
    pageEl.innerHTML =
      '<header class="dating-card pair-hero-card">' +
      '<div class="pair-orbital">' +
      '<button type="button" class="pair-orbital-self" data-back-matches title="' +
      esc(myCopy.name) +
      '" aria-label="' +
      esc(ui.backToMatches.replace('{sign}', myCopy.name)) +
      '">' +
      '<img src="' +
      esc(myDef.icon) +
      '" alt="' +
      esc(myCopy.name) +
      '" />' +
      '</button>' +
      '<span class="pair-orbital-line" aria-hidden="true"></span>' +
      '<span class="pair-orbital-score tabular-nums">' +
      pairPercent +
      '%</span>' +
      '<span class="pair-orbital-line" aria-hidden="true"></span>' +
      '<div class="pair-orbital-partner">' +
      '<img src="' +
      esc(pDef.icon) +
      '" alt="' +
      esc(pCopy.name) +
      '" />' +
      '</div>' +
      '</div>' +
      '<h1 class="detail-title">' +
      esc(pCopy.name) +
      '</h1>' +
      '<div class="detail-meta tabular-nums">' +
      '<span class="detail-role-tag">' +
      esc(ui.partnerMatchFor.replace('{sign}', myCopy.name)) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(birthRange) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(ui.elements[pDef.element]) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(pCopy.planet) +
      '</span><span aria-hidden="true">\u00b7</span>' +
      '<span>' +
      esc(ui.qualities[pDef.quality]) +
      '</span>' +
      '</div>' +
      '</header>' +
      '<div class="detail-grid">' +
      '<div class="detail-col-main detail-stack">' +
      '<section class="dating-card">' +
      '<h2 class="card-heading">' +
      esc(whyTitle) +
      '</h2>' +
      '<p class="body-copy">' +
      esc(reading.fullWhy) +
      '</p>' +
      '<div class="card-sub-section">' +
      '<h3 class="guidance-heading">' +
      esc(ui.balanceTipLabel) +
      '</h3>' +
      '<p class="body-copy">' +
      esc(reading.balanceTip) +
      '</p>' +
      '</div>' +
      '</section>' +
      '<section class="dating-card">' +
      '<h2 class="card-heading">' +
      esc(loveTitle) +
      '</h2>' +
      '<div class="archetype-line">' +
      esc(pCopy.archetype) +
      '</div>' +
      '<p class="body-copy">' +
      esc(pCopy.loveEssence) +
      '</p>' +
      '</section>' +
      '</div>' +
      '<div class="detail-col-side detail-stack">' +
      '<section class="dating-card">' +
      '<h2 class="card-heading">' +
      esc(traitsTitle) +
      '</h2>' +
      buildTraitsHtml(pCopy.positiveTraits, pCopy.negativeTraits, ui) +
      '</section>' +
      '<section class="dating-card partner-top3-card">' +
      '<h3 class="partner-top3-heading">' +
      esc(partnerTopTitle) +
      '</h3>' +
      '<div class="partner-top3-grid">' +
      partnerTopMatchesHtml +
      '</div>' +
      '</section>' +
      '<div class="actions-stack">' +
      '<button type="button" class="nav-btn-primary" data-explore-partner>' +
      '<span>' +
      esc(ui.explorePartnerOwn.replace('{partner}', pCopy.name)) +
      '</span>' +
      SVG.arrowRight +
      '</button>' +
      '<div class="nav-row">' +
      '<button type="button" class="nav-btn-prev" data-back-matches>' +
      SVG.back +
      '<span>' +
      esc(ui.backToMatches.replace('{sign}', myCopy.name)) +
      '</span>' +
      '</button>' +
      '<button type="button" class="nav-btn-home" data-home>' +
      SVG.wheel +
      '<span>' +
      esc(ui.backToWheel) +
      '</span>' +
      '</button>' +
      '</div>' +
      '</div>' +
      '</div>' +
      '</div>';

    pageEl.addEventListener('click', function (e) {
      var thirdBtn = closest(e.target, '[data-open-third-match]');
      if (thirdBtn) {
        actions.navigateTo({
          page: 'partner',
          sign: partnerId,
          partner: thirdBtn.getAttribute('data-open-third-match'),
        });
        return;
      }
      if (closest(e.target, '[data-back-matches]')) {
        actions.navigateTo({ page: 'matches', sign: mySignId });
        return;
      }
      if (closest(e.target, '[data-explore-partner]')) {
        actions.navigateTo({ page: 'matches', sign: partnerId });
        return;
      }
      if (closest(e.target, '[data-home]')) {
        actions.backToSelector();
      }
    });

    container.appendChild(pageEl);
  };
})();
