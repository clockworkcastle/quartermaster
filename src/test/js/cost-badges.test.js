// Show API Costs (cost-badges.js): a button says what it does (data-action, data-field-*, data-units) and gets a small
// badge with Steward's price for it (GET /api/allowances/actions/{action}/price), number first; with the setting off,
// nothing is asked or added.
const test = require('node:test');
const assert = require('node:assert/strict');
const { load, settle } = require('./load-scripts');

const price = text => ({ cost: 1, unit: 'calls', text });
const page = on => load(['app.js', 'ui.js', 'cost-badges.js'], {
  html: '<button id="one" data-action="highlights">Look</button><button id="many" data-action="squads" data-units="75">Squads</button>' +
        '<button id="fields" data-action="post-match" data-field-events="true" data-field-commentary="false">Post-Match</button>' +
        '<button id="plain">Plain</button><button id="priced" data-cost-text="~72 calls">Follow</button>',
  before: w => { w.SHOW_API_COSTS = on; },
  routes: {
    '/api/allowances/actions/highlights/price': price('1 call'),
    '/api/allowances/actions/squads/price?units=75': price('up to 75 calls'),
    '/api/allowances/actions/post-match/price?events=true&commentary=false': price('4 calls')
  } });
const badge = (w, id) => { const b = w.document.getElementById(id).querySelector('[data-api-cost]'); return b ? b.textContent : null; };

test('Show API Costs on: each data-action button has Steward\'s price for what it does, number first', async () => {
  const w = page(true);
  w.CostBadges.mark(w.document);
  await settle(); await settle();
  assert.equal(badge(w, 'one'), '1 call', 'one run of the action: no count from the page');
  assert.equal(badge(w, 'many'), '75 calls (max)', 'a count: units, the most it can be, (max) after');
  assert.equal(badge(w, 'fields'), '4 calls', 'its fields priced by Steward');
  assert.equal(badge(w, 'plain'), null, 'not a spending button');
  assert.equal(badge(w, 'priced'), '~72 calls', 'priced by Steward already (a plan, a learnt match): its line as given');
  assert.ok(!w.calls.some(c => /confirmation/.test(c.url || c)), 'a price, not an offer');
});

test('Show API Costs off: no badge, and nothing asked', async () => {
  const w = page(false);
  w.CostBadges.mark(w.document);
  await settle(); await settle();
  assert.equal(badge(w, 'one'), null);
  assert.ok(!w.calls.some(c => /allowances\/offer/.test(c.url || c)), 'no offers asked for');
});
