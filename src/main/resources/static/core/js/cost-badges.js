// Show API Costs (Settings › General, off unless switched on; steward-offers): a small badge on each button that
// spends an API's calls, with Steward's price for it, number first ("1 call", "75 calls (max)" for an "up to"). A
// button says what it does, never what it costs: data-action (a Steward action), its fields as data-field-<name>
// attributes (data-field-commentary="true") and data-units for a count (default 1); or, for work Steward has already
// priced as a whole (a plan, a learnt match), its line in data-cost-text. The price is Steward's
// (GET /api/allowances/actions/{action}/price: no API calls), asked once per action and fields on the page;
// CostBadges.refresh() asks again (after work has run). With the setting off nothing is asked or added.
(function () {
  var asked = {};

  /** Steward's price, short: "up to 75 calls" -> "75 calls (max)". */
  function badgeText(p) {
    var t = String((p && p.text) || '');
    return (/^up to /.test(t) ? t.slice(6) + ' (max)' : t) || null;   // number first: "75 calls (max)"
  }

  /** What a button does, as /price's query: its data-field-* attributes, then data-units. */
  function queryOf(btn) {
    var q = [];
    btn.getAttributeNames().forEach(function (name) {
      if (name.indexOf('data-field-') === 0) q.push(encodeURIComponent(name.slice(11)) + '=' + encodeURIComponent(btn.getAttribute(name)));
    });
    var units = parseInt(btn.getAttribute('data-units'), 10);
    if (!isNaN(units)) q.push('units=' + units);
    return q.join('&');
  }

  function costOf(action, query) {
    var key = action + '?' + query;
    if (!asked[key]) {
      asked[key] = App.getJson('/api/allowances/actions/' + encodeURIComponent(action) + '/price' + (query ? '?' + query : ''))
        .then(badgeText).catch(function () { return null; });   // not an action Steward knows, or the server's away: no badge
    }
    return asked[key];
  }

  /** Badges every button under root marked data-action, or brings its badge up to date. */
  function mark(root) {
    if (window.SHOW_API_COSTS !== true) return;
    var list = (root || document).querySelectorAll('[data-action], [data-cost-text]');
    for (var i = 0; i < list.length; i++) {
      (function (btn) {
        var given = btn.getAttribute('data-cost-text');
        var cost = given !== null ? Promise.resolve(given || null) : costOf(btn.getAttribute('data-action'), queryOf(btn));
        cost.then(function (t) {
          var old = btn.querySelector('[data-api-cost]');
          if (old && old.textContent === t) return;
          if (old) old.remove();
          if (!t) return;
          var b = document.createElement('span');
          b.className = 'badge rounded-pill text-bg-light border ms-1 fw-normal';
          b.setAttribute('data-api-cost', '');
          b.textContent = t;
          btn.appendChild(b);
        });
      })(list[i]);
    }
  }

  /** Asks Steward again for every badge (what's left has changed). */
  function refresh() {
    asked = {};
    mark(document);
  }

  // pages draw their buttons as they go: badge them once the page has settled after each change
  var observer = null, pending = false;
  function watch() {
    // (all attributes: a data-field-* can change, and attributeFilter takes no prefix; marking again is cheap)
    observer.observe(document.body, { childList: true, subtree: true, attributes: true });
  }
  function later() {
    if (pending) return;
    pending = true;
    setTimeout(function () { pending = false; observer.disconnect(); mark(document); watch(); }, 0);
  }
  if (window.SHOW_API_COSTS === true && typeof MutationObserver === 'function' && document.body) {
    observer = new MutationObserver(later);
    watch();
    later();
  }

  window.CostBadges = { mark: mark, refresh: refresh };
})();
