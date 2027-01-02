import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { bodyOf, CarProblem, monthlyCost, reach, readCar, readChoices, readAmount } from '../src/cars.js';
import { createService } from '../src/service.js';

const car = (fields = {}) => readCar({ id: '1', year: '2026', make: 'Toyota', model: 'Corolla', fuelType1: 'Regular Gasoline', ...fields });
const near = (value, wanted, by) => assert.ok(Math.abs(value - wanted) <= by, `${value} is not near ${wanted}`);

// The first cases are the ones in the app's CarsTest.kt, with the same answers.

test('a petrol car in Indian units', () => {
  const corolla = car({ comb08: '35', city08: '32', highway08: '41', co2TailpipeGpm: '254.0', displ: '2.0', cylinders: '4', trany: 'Automatic (AV-S10)', combE: '0.0', range: '0' });
  near(corolla.kmPerLitre, 14.88, 0.005);
  assert.equal(corolla.co2PerKm, 158);
  assert.equal(corolla.version, '2.0 L, 4 cylinders, Automatic (AV-S10)');
  assert.equal(corolla.kwhPer100Km, null);
  assert.equal(corolla.rangeKm, null);
  near(monthlyCost(corolla, 1000, 100), 6720, 1);
  assert.equal(car({ atvType: 'Hybrid' }).fuel, 'Petrol, hybrid');
});

test('an electric car has no litres', () => {
  const tesla = car({ fuelType1: 'Electricity', atvType: 'EV', comb08: '137', combE: '24.6398', range: '363', co2TailpipeGpm: '0.0' });
  assert.equal(tesla.kmPerLitre, null);
  near(tesla.kwhPer100Km, 15.31, 0.005);
  assert.equal(tesla.rangeKm, 584);
  assert.equal(tesla.co2PerKm, 0);
  near(monthlyCost(tesla, 1000, 8), 1225, 1);
  near(reach(tesla).km, 6.53, 0.01);
  assert.match(reach(tesla).on, /electricity/);
});

test('a plug-in car gets no single cost', () => {
  const prius = car({ atvType: 'Plug-in Hybrid', comb08: '48', combE: '26.0', range: '', rangeA: '45' });
  assert.equal(prius.rangeKm, 72);
  near(prius.kmPerLitre, 20.4, 0.05);
  assert.equal(monthlyCost(prius, 1000, 100), null);
  assert.match(reach(prius).on, /battery empty/);
});

test('other and second fuels are named, and hydrogen has no CO2', () => {
  const mirai = car({ fuelType1: 'Hydrogen', comb08: '74', co2TailpipeGpm: '0.0' });
  assert.equal(mirai.energy, 'other');
  assert.equal(mirai.co2PerKm, 0);
  assert.equal(reach(mirai), null);
  assert.equal(car({ fuelType2: 'Natural Gas', atvType: 'Bifuel (CNG)' }).fuel, 'Petrol or natural gas');
  assert.equal(car({ fuelType2: 'E85', atvType: 'FFV' }).fuel, 'Petrol or E85');
  assert.equal(reach(car({ fuelType1: 'Diesel', comb08: '30' })).on, 'one litre of diesel');
});

test('missing figures stay missing', () => {
  const bare = car({ comb08: '0', co2TailpipeGpm: '-1', displ: null, cylinders: '' });
  assert.equal(bare.kmPerLitre, null);
  assert.equal(bare.co2PerKm, null);
  assert.equal(monthlyCost(bare, 1000, 100), null);
  assert.equal(reach(bare), null);
  assert.equal(bare.version, '');
});

test('the three shapes of a menu, and answers that are no menu', () => {
  const audi = { text: 'Audi', value: 'Audi' };
  assert.deepEqual(readChoices({ menuItem: [audi, { text: 'BMW', value: 'BMW' }] }).map((c) => c.value), ['Audi', 'BMW']);
  assert.deepEqual(readChoices({ menuItem: audi }), [audi]);
  assert.deepEqual(readChoices(null), []);
  for (const wrong of [[], {}, 5, { menuItem: 5 }, { menuItem: [5] }]) assert.throws(() => readChoices(wrong), CarProblem);
  for (const wrong of [null, [], {}, { id: '1' }]) assert.throws(() => readCar(wrong), CarProblem);
});

test('every example is complete and has a body', () => {
  const examples = JSON.parse(readFileSync(new URL('../src/examples.json', import.meta.url))).map(readCar);
  assert.ok(examples.length >= 4);
  for (const example of examples) assert.ok(reach(example).km > 1, example.name);
  assert.deepEqual(new Set(examples.map(bodyOf)), new Set(['saloon', 'pickup', 'suv']));
});

test('names with special signs arrive whole, and a list is loaded once', async () => {
  const asked = [];
  const service = createService(async (url) => { asked.push(new URL(url)); return new Response('{"menuItem":{"text":"a","value":"1"}}'); });
  await service.versions(2026, 'Rolls-Royce', 'A & B / 100% + C');
  await service.versions(2026, 'Rolls-Royce', 'A & B / 100% + C');
  assert.equal(asked.length, 1);
  assert.equal(asked[0].searchParams.get('model'), 'A & B / 100% + C');
});

test('problems are told in words, and a failure is asked for again', async () => {
  const answers = [() => new Response('x', { status: 404 }), () => new Response('down', { status: 503 }), () => new Response('<html>'), () => { throw new TypeError('offline'); }, () => new Response('{"menuItem":{"text":"Audi","value":"Audi"}}')];
  const service = createService(async () => answers.shift()());
  await assert.rejects(service.makes(2026), /no longer listed/);
  await assert.rejects(service.makes(2026), /has a problem/);
  await assert.rejects(service.makes(2026), /doesn't understand/);
  await assert.rejects(service.makes(2026), /can't be reached/);
  assert.equal((await service.makes(2026))[0].value, 'Audi');
});

test('amounts are read the way people write them, and never guessed', () => {
  for (const [words, amount] of [['103.5', 103.5], ['₹100', 100], ['1,000', 1000], ['1,00,000', 100000], [' 95 ', 95], ['', null]]) assert.equal(readAmount(words), amount, words);
  for (const words of ['103,50', '-5', '0', '1e9', 'abc', '1,03.5']) assert.ok(Number.isNaN(readAmount(words)), words);
});

test('the drawn car follows the size class', () => {
  const body = (size) => bodyOf({ size });
  assert.deepEqual(['Midsize Cars', 'Small Station Wagons', 'Special Purpose Vehicle, minivan 2WD', 'Small Sport Utility Vehicle 4WD', 'Standard Pickup Trucks'].map(body), ['saloon', 'suv', 'van', 'suv', 'pickup']);
});
