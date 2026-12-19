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

  var ICON_X =
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>';
  var ICON_GLOBE =
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20"/><path d="M2 12h20"/></svg>';
  var ICON_CHECK =
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 6 9 17l-5-5"/></svg>';
  var ICON_SUN =
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="4"/><path d="M12 2v2"/><path d="M12 20v2"/><path d="m4.93 4.93 1.41 1.41"/><path d="m17.66 17.66 1.41 1.41"/><path d="M2 12h2"/><path d="M20 12h2"/><path d="m6.34 17.66-1.41 1.41"/><path d="m19.07 4.93-1.41 1.41"/></svg>';
  var ICON_MOON =
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"/></svg>';
  var ICON_MONITOR =
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="20" height="14" x="2" y="3" rx="2"/><line x1="8" x2="16" y1="21" y2="21"/><line x1="12" x2="12" y1="17" y2="21"/></svg>';

  var THEME_COPY = {
    en: { title: 'Settings', label: 'Appearance', system: 'System', light: 'Light', dark: 'Dark' },
    nl: { title: 'Instellingen', label: 'Weergave', system: 'Systeem', light: 'Licht', dark: 'Donker' },
    fr: { title: 'Param\u00e8tres', label: 'Apparence', system: 'Syst\u00e8me', light: 'Clair', dark: 'Sombre' },
    es: { title: 'Ajustes', label: 'Apariencia', system: 'Sistema', light: 'Claro', dark: 'Oscuro' },
    de: { title: 'Einstellungen', label: 'Erscheinungsbild', system: 'System', light: 'Hell', dark: 'Dunkel' },
    it: { title: 'Impostazioni', label: 'Aspetto', system: 'Sistema', light: 'Chiaro', dark: 'Scuro' },
    pt: { title: 'Defini\u00e7\u00f5es', label: 'Apar\u00eancia', system: 'Sistema', light: 'Claro', dark: 'Escuro' },
    ru: { title: '\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438', label: '\u041e\u0444\u043e\u0440\u043c\u043b\u0435\u043d\u0438\u0435', system: '\u0421\u0438\u0441\u0442\u0435\u043c\u0430', light: '\u0421\u0432\u0435\u0442\u043b\u0430\u044f', dark: '\u0422\u0451\u043c\u043d\u0430\u044f' },
    bg: { title: '\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438', label: '\u0412\u044a\u043d\u0448\u0435\u043d \u0432\u0438\u0434', system: '\u0421\u0438\u0441\u0442\u0435\u043c\u0430', light: '\u0421\u0432\u0435\u0442\u044a\u043b', dark: '\u0422\u044a\u043c\u0435\u043d' },
    pl: { title: 'Ustawienia', label: 'Wygl\u0105d', system: 'System', light: 'Jasny', dark: 'Ciemny' },
    tr: { title: 'Ayarlar', label: 'G\u00f6r\u00fcn\u00fcm', system: 'Sistem', light: 'A\u00e7\u0131k', dark: 'Koyu' },
    zh: { title: '\u8bbe\u7f6e', label: '\u5916\u89c2', system: '\u7cfb\u7edf', light: '\u6d45\u8272', dark: '\u6df1\u8272' },
    hi: { title: '\u0938\u0947\u091f\u093f\u0902\u0917\u094d\u0938', label: '\u0925\u0940\u092e', system: '\u0938\u093f\u0938\u094d\u091f\u092e', light: '\u0932\u093e\u0907\u091f', dark: '\u0921\u093e\u0930\u094d\u0915' },
    ar: { title: '\u0627\u0644\u0625\u0639\u062f\u0627\u062f\u0627\u062a', label: '\u0627\u0644\u0645\u0638\u0647\u0631', system: '\u0627\u0644\u0646\u0638\u0627\u0645', light: '\u0641\u0627\u062a\u062d', dark: '\u062f\u0627\u0643\u0646' },
    ja: { title: '\u8a2d\u5b9a', label: '\u5916\u89b3', system: '\u30b7\u30b9\u30c6\u30e0', light: '\u30e9\u30a4\u30c8', dark: '\u30c0\u30fc\u30af' },
    ko: { title: '\uc124\uc815', label: '\ud14c\ub9c8', system: '\uc2dc\uc2a4\ud15c', light: '\ub77c\uc774\ud2b8', dark: '\ub2e4\ud06c' },
  };

  window.SUNSIGNS.renderSettingsModal = function (root, state, actions) {
    var S = window.SUNSIGNS;
    var ui = S.getUI(state.lang);
    var tCopy = THEME_COPY[state.lang] || THEME_COPY.en;
    var activeTheme = state.themePref || 'system';

    var backdrop = document.createElement('div');
    backdrop.className = 'modal-backdrop';
    backdrop.setAttribute('role', 'dialog');
    backdrop.setAttribute('aria-modal', 'true');
    backdrop.setAttribute('aria-labelledby', 'settings-title');

    var themeOptions = [
      { id: 'system', label: tCopy.system, icon: ICON_MONITOR },
      { id: 'light', label: tCopy.light, icon: ICON_SUN },
      { id: 'dark', label: tCopy.dark, icon: ICON_MOON },
    ];

    var themeButtonsHtml = themeOptions
      .map(function (opt) {
        var isAct = opt.id === activeTheme;
        return (
          '<button type="button" class="theme-seg-btn' +
          (isAct ? ' active' : '') +
          '" data-theme-opt="' +
          esc(opt.id) +
          '" aria-pressed="' +
          (isAct ? 'true' : 'false') +
          '">' +
          opt.icon +
          '<span>' +
          esc(opt.label) +
          '</span>' +
          '</button>'
        );
      })
      .join('');

    var langButtonsHtml = S.LANGUAGES.map(function (opt) {
      var active = opt.code === state.lang;
      return (
        '<button type="button" class="lang-btn' +
        (active ? ' active' : '') +
        '" data-lang="' +
        esc(opt.code) +
        '">' +
        '<span>' +
        esc(opt.nativeName) +
        '</span>' +
        (active ? ICON_CHECK : '') +
        '</button>'
      );
    }).join('');

    backdrop.innerHTML =
      '<div class="modal-panel">' +
      '<div class="modal-header">' +
      '<h2 id="settings-title" class="modal-title">' +
      esc(tCopy.title) +
      '</h2>' +
      '<button type="button" class="modal-close-btn" data-close aria-label="' +
      esc(ui.closeButton) +
      '">' +
      ICON_X +
      '</button>' +
      '</div>' +
      '<div class="modal-body">' +
      '<div>' +
      '<div class="modal-section-label">' +
      ICON_SUN +
      '<span>' +
      esc(tCopy.label) +
      '</span></div>' +
      '<div class="theme-segmented">' +
      themeButtonsHtml +
      '</div>' +
      '</div>' +
      '<div>' +
      '<div class="modal-section-label">' +
      ICON_GLOBE +
      '<span>' +
      esc(ui.languageLabel) +
      '</span></div>' +
      '<div class="lang-grid">' +
      langButtonsHtml +
      '</div>' +
      '</div>' +
      '</div>' +
      '<div class="modal-footer">' +
      '<button type="button" class="modal-close-pill" data-close>' +
      esc(ui.closeButton) +
      '</button>' +
      '</div>' +
      '</div>';

    backdrop.addEventListener('click', function (e) {
      if (e.target === backdrop || closest(e.target, '[data-close]')) {
        actions.closeModal();
        return;
      }
      var themeBtn = closest(e.target, '[data-theme-opt]');
      if (themeBtn) {
        actions.changeTheme(themeBtn.getAttribute('data-theme-opt'));
        return;
      }
      var langBtn = closest(e.target, '[data-lang]');
      if (langBtn) {
        actions.changeLang(langBtn.getAttribute('data-lang'));
      }
    });

    root.appendChild(backdrop);
  };

  window.SUNSIGNS.renderHelpModal = function (root, state, actions) {
    var S = window.SUNSIGNS;
    var ui = S.getUI(state.lang);

    var backdrop = document.createElement('div');
    backdrop.className = 'modal-backdrop help-backdrop';
    backdrop.setAttribute('role', 'dialog');
    backdrop.setAttribute('aria-modal', 'true');
    backdrop.setAttribute('aria-labelledby', 'help-grid-title');

    var monthOptionsHtml = ui.monthsLong
      .map(function (m, idx) {
        return '<option value="' + (idx + 1) + '">' + esc(m) + '</option>';
      })
      .join('');

    var dayOptionsHtml = '';
    for (var d = 1; d <= 31; d++) {
      dayOptionsHtml += '<option value="' + d + '">' + d + '</option>';
    }

    var cardsHtml = S.SIGN_ORDER.map(function (signId) {
      var def = S.SIGNS[signId];
      var copy = S.getSignCopy(state.lang, signId);
      var range = S.formatDateRange(state.lang, def.birthStart, def.birthEnd, true);
      return (
        '<button type="button" class="help-sign-btn" data-sign="' +
        esc(signId) +
        '">' +
        '<img src="' +
        esc(def.icon) +
        '" alt="' +
        esc(copy.name) +
        '" />' +
        '<span class="help-sign-name">' +
        esc(copy.name) +
        '</span>' +
        '<span class="help-sign-dates tabular-nums">' +
        esc(range) +
        '</span>' +
        '</button>'
      );
    }).join('');

    backdrop.innerHTML =
      '<button type="button" class="help-close-fixed" data-close aria-label="' +
      esc(ui.closeButton) +
      '">' +
      ICON_X +
      '</button>' +
      '<div class="help-content">' +
      '<h2 id="help-grid-title" class="help-title">' +
      esc(ui.helpTitle) +
      '</h2>' +
      '<p class="help-subtitle">' +
      esc(ui.helpSubtitle) +
      '</p>' +
      '<form class="birthday-finder" data-birthday-form>' +
      '<label class="birthday-prompt" for="birth-month">' +
      esc(ui.birthdayPrompt) +
      '</label>' +
      '<div class="birthday-controls">' +
      '<select id="birth-month" class="birthday-select" aria-label="Birth month">' +
      monthOptionsHtml +
      '</select>' +
      '<select id="birth-day" class="birthday-select" aria-label="Birth day">' +
      dayOptionsHtml +
      '</select>' +
      '<button type="submit" class="birthday-submit-btn">' +
      esc(ui.findMySignBtn) +
      '</button>' +
      '</div>' +
      '<div class="birthday-result hidden" data-birthday-result></div>' +
      '</form>' +
      '<div class="help-grid">' +
      cardsHtml +
      '</div>' +
      '</div>';

    var form = backdrop.querySelector('[data-birthday-form]');
    var resultEl = backdrop.querySelector('[data-birthday-result]');

    if (form) {
      form.addEventListener('submit', function (e) {
        e.preventDefault();
        var monthVal = parseInt(backdrop.querySelector('#birth-month').value, 10) || 1;
        var dayVal = parseInt(backdrop.querySelector('#birth-day').value, 10) || 1;
        var foundId = S.getSignByBirthday(monthVal, dayVal);
        var foundDef = S.SIGNS[foundId];
        var foundCopy = S.getSignCopy(state.lang, foundId);

        var cards = backdrop.querySelectorAll('.help-sign-btn');
        for (var i = 0; i < cards.length; i++) {
          cards[i].classList.toggle('highlighted', cards[i].getAttribute('data-sign') === foundId);
        }

        if (resultEl) {
          resultEl.classList.remove('hidden');
          resultEl.innerHTML =
            '<button type="button" class="birthday-found-btn" data-sign="' +
            esc(foundId) +
            '">' +
            '<img src="' +
            esc(foundDef.icon) +
            '" alt="" />' +
            '<span>' +
            esc(ui.birthdayFound.replace('{sign}', foundCopy.name)) +
            ' \u2192</span>' +
            '</button>';
        }
      });
    }

    backdrop.addEventListener('click', function (e) {
      if (e.target === backdrop || closest(e.target, '[data-close]')) {
        actions.closeModal();
        return;
      }
      var signBtn = closest(e.target, '[data-sign]');
      if (signBtn) {
        actions.selectFromHelp(signBtn.getAttribute('data-sign'));
      }
    });

    root.appendChild(backdrop);
  };
})();
