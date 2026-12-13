// Run with: node web/engine.test.js
// Mirrors android/app/src/test/.../EngineTest.kt, with 2,000 seeded games.
const assert = require('node:assert/strict');
const { SUITS, makeRng, seeded, Game, Bot, FruitSwap } = require('./engine.js');

const sum = (xs) => xs.reduce((a, b) => a + b, 0);

let trades = 0;
let rejectedActions = 0;
for (let seed = 0; seed < 2000; seed++) {
  const rng = makeRng(seeded(seed));
  const g = new Game(['A', 'B', 'C', 'D'], 240, rng);
  const bots = [0, 1, 2, 3].map((i) => new Bot(i, rng));
  assert.equal(g.deckCounts[SUITS[g.goal].partner], 12);
  assert.equal(sum(g.deckCounts), 40);
  g.players.forEach((p, i) => assert.equal(g.cardCount(i), 10));
  while (!g.finished) {
    for (const b of bots) {
      if (rng.double() < 0.35) {
        const r = b.act(g);
        if (r && r.type === 'rejected') rejectedActions++;
      }
    }
    assert.equal(sum(g.players.map((p) => p.chips)), 1200);
    for (let s = 0; s < 4; s++) assert.equal(sum(g.players.map((p) => p.hand[s])), g.deckCounts[s]);
    assert.ok(g.players.every((p) => p.chips >= 0 && p.hand.every((n) => n >= 0)));
    g.tick();
  }
  const total = sum(g.players.map((p) => p.chips));
  assert.ok(total >= 1398 && total <= 1400, `chips after payout: ${total}`);
  assert.equal(g.payouts.length, 4);
  trades += g.trades.length;
}

for (let seed = 0; seed < 2000; seed++) {
  const rng = makeRng(seeded(seed));
  const g = new FruitSwap(rng);
  let guard = 0;
  while (!g.finished && guard++ < 20) g.answer(rng.bool());
  assert.ok(g.finished);
  assert.equal(g.basket.length, 6);
  assert.ok(!g.clues.includes(g.giggle));
  assert.ok(g.stars >= 1 && g.stars <= 3);
}

console.log(`OK: 2000 bot games (${(trades / 2000).toFixed(1)} trades per game, ${rejectedActions} rejected bot actions), 2000 Fruit Swap games`);
