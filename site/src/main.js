import '@fontsource-variable/overpass';
import './style.css';
import { bodyOf, CarProblem, monthlyCost, reach, readCar } from './cars.js';
import raw from './examples.json';
import { createService } from './service.js';

const $ = (id) => document.getElementById(id);
const service = createService();
const examples = raw.map(readCar);
const COLOURS = ['yellow', 'white'];
const one = (value) => value.toLocaleString('en-IN', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
const rupees = (value) => `₹${Math.round(value).toLocaleString('en-IN')}`;
const short = (car) => `${car.make} ${car.model}`;

function make(tag, props = {}, ...inside) {
  const element = Object.assign(document.createElement(tag), props);
  element.append(...inside);
  return element;
}

const cars = [examples[0], examples[1]];
let lane = 0; // the car that the lists change
let road = null;

/* What the page remembers in this browser. */
const KEEP = 'gaadi-costs';
const costs = { km: '1000', petrol: '', diesel: '', electric: '' };
try {
  const old = JSON.parse(localStorage.getItem(KEEP));
  for (const key of Object.keys(costs)) if (typeof old?.[key] === 'string') costs[key] = old[key];
} catch { /* nothing kept, or storage is off */ }

/* The road */

const signs = [...document.querySelectorAll('.sign')];
const ways = () => cars.map((car) => car && reach(car));

function drive() {
  const far = ways();
  signs.forEach((sign, i) => { sign.hidden = !far[i]; });
  road?.drive(cars.map((car, i) => (far[i] ? { km: far[i].km, body: bodyOf(car) } : null)));
}

async function startRoad() {
  const holder = $('road');
  try {
    if (!window.WebGL2RenderingContext || navigator.connection?.saveData) throw new Error('No 3D here');
    const [{ createRoad }] = await Promise.all([import('./road.js'), document.fonts.load('800 82px "Overpass Variable"')]);
    road = createRoad(holder, {
      still: matchMedia('(prefers-reduced-motion: reduce)').matches,
      onPlace(i, x, y, km) {
        signs[i].textContent = `${one(km)} km`;
        const edge = signs[i].offsetWidth / 2 + 8;
        const inside = Math.min(Math.max(x, edge), holder.clientWidth - edge);
        signs[i].style.transform = `translate(${inside}px, ${y}px) translate(-50%, -100%)`;
      },
      onLost(lost) { holder.toggleAttribute('data-ready', !lost); },
    });
    drive();
    holder.toggleAttribute('data-ready', true);
  } catch (problem) {
    console.warn('The 3D road could not start.', problem);
    document.body.classList.add('flat');
    $('again').hidden = true;
  }
}

/* Everything that depends on the chosen cars */

function showResults() {
  $('results').replaceChildren(...cars.flatMap((car, i) => {
    if (!car) return [];
    const way = reach(car);
    return [make('p', { className: COLOURS[i] },
      make('strong', {}, way ? `${one(way.km)} km` : 'No figure'),
      make('span', {}, car.name),
      make('small', {}, way ? `on ${way.on}` : `The source has none for ${car.fuel.toLowerCase() || 'this car'}.`))];
  }));
  const mixed = cars.every((car) => car && reach(car)) && (cars[0].energy === 'electric') !== (cars[1].energy === 'electric');
  if (mixed) $('results').append(make('p', { className: 'mixed' }, 'A litre and a unit are not the same amount of energy. To compare these two, use the cost below.'));
  document.querySelectorAll('[data-lane]').forEach((button, i) => {
    button.className = COLOURS[i];
    button.setAttribute('aria-pressed', String(lane === i));
    button.textContent = cars[i] ? short(cars[i]) : 'Add a second car';
  });
  $('remove').hidden = !cars[1];
}

const FIELDS = [
  ['km', 'Km you drive in a month', () => true],
  ['petrol', '₹ for a litre of petrol', (car) => car.energy === 'petrol'],
  ['diesel', '₹ for a litre of diesel', (car) => car.energy === 'diesel'],
  ['electric', '₹ for a unit of electricity', (car) => car.energy === 'electric'],
];

function showInputs() {
  const needed = FIELDS.filter(([, , fits]) => cars.some((car) => car && fits(car)));
  const form = $('costs');
  const names = needed.map(([name]) => name).join();
  if (form.dataset.names === names) return;
  form.dataset.names = names;
  form.replaceChildren(...needed.map(([name, words]) => {
    const input = make('input', { type: 'text', inputMode: 'decimal', autocomplete: 'off', maxLength: 9, name, value: costs[name] });
    input.addEventListener('input', () => {
      costs[name] = input.value;
      try { localStorage.setItem(KEEP, JSON.stringify(costs)); } catch { /* storage is off */ }
      showBill();
    });
    return make('label', {}, words, input);
  }));
}

const typed = (name) => {
  const words = costs[name].trim().replaceAll(',', '');
  return /^\d*\.?\d+$|^\d+\.$/.test(words) && Number(words) > 0 ? Number(words) : null;
};

function monthOf(car) {
  const km = typed('km');
  if (car.energy === 'plug-in') return { why: 'No single answer: it depends on how often you charge.' };
  if (!reach(car)) return { why: 'The source has no figure for this car.' };
  if (!km) return { why: 'Enter how far you drive.' };
  const price = typed(car.energy);
  if (!price) return { why: `Enter what you pay for ${car.energy === 'electric' ? 'electricity' : car.energy}.` };
  return { cost: monthlyCost(car, km, price) };
}

function showBill() {
  const months = cars.map((car) => car && monthOf(car));
  const rows = cars.flatMap((car, i) => (car ? [make('p', { className: COLOURS[i] },
    make('span', {}, short(car)),
    months[i].cost === undefined ? make('small', {}, months[i].why) : make('strong', {}, rupees(months[i].cost)))] : []));
  const [a, b] = months.map((month) => month?.cost);
  if (a !== undefined && b !== undefined && Math.round(a) !== Math.round(b)) {
    rows.push(make('p', { className: 'gap' }, `The ${short(a < b ? cars[0] : cars[1])} saves you ${rupees(Math.abs(a - b))} a month.`));
  }
  $('bill').replaceChildren(...rows);
}

const ROWS = [
  ['Runs on', (c) => c.fuel],
  ['Combined', (c) => c.kmPerLitre && `${one(c.kmPerLitre)} km per litre`],
  ['In the city', (c) => c.cityKmPerLitre && `${one(c.cityKmPerLitre)} km per litre`],
  ['On the highway', (c) => c.highwayKmPerLitre && `${one(c.highwayKmPerLitre)} km per litre`],
  ['Electricity', (c) => c.kwhPer100Km && `${one(c.kwhPer100Km)} kWh per 100 km`],
  ['Electric range', (c) => c.rangeKm && `${c.rangeKm} km`],
  ['CO₂ from the exhaust', (c) => c.co2PerKm !== null && `${c.co2PerKm} g per km`],
  ['Engine', (c) => c.version],
  ['Drive', (c) => c.drive],
  ['Size class', (c) => c.size],
];

function showTable() {
  const live = cars.filter(Boolean);
  const head = make('tr', {}, make('td'), ...live.map((car) => make('th', { scope: 'col' }, car.name)));
  const rows = ROWS.map(([name, read]) => [name, live.map(read)])
    .filter(([, values]) => values.some(Boolean))
    .map(([name, values]) => make('tr', {}, make('th', { scope: 'row' }, name), ...values.map((value) => make('td', {}, value || 'No figure'))));
  $('table').replaceChildren(make('table', {}, make('thead', {}, head), make('tbody', {}, ...rows)));
}

function show() {
  showResults();
  showInputs();
  showBill();
  showTable();
  drive();
}

/* The lists */

const LISTS = [
  { id: 'year', first: 'Year', load: () => service.years() },
  { id: 'make', first: 'Maker', load: (year) => service.makes(year) },
  { id: 'model', first: 'Model', load: (year, maker) => service.models(year, maker) },
  { id: 'version', first: 'Version', load: (year, maker, model) => service.versions(year, maker, model) },
];
let step = 0; // a later choice makes an earlier answer worthless

function empty(from, words) {
  LISTS.slice(from).forEach(({ id, first }, i) => {
    $(id).replaceChildren(make('option', { value: '' }, i === 0 && words ? words : first));
    $(id).disabled = true;
  });
}

function fail(problem, again) {
  if (!(problem instanceof CarProblem)) throw problem;
  $('problem').hidden = false;
  $('problem').firstElementChild.textContent = problem.message;
  $('retry').onclick = again;
}

async function fill(at) {
  step += 1;
  const mine = step;
  $('problem').hidden = true;
  empty(at, 'Loading…');
  try {
    const chosen = LISTS.slice(0, at).map(({ id }) => $(id).value);
    const choices = await LISTS[at].load(...chosen);
    if (mine !== step) return;
    const list = $(LISTS[at].id);
    const first = choices.length ? LISTS[at].first : 'None listed';
    list.replaceChildren(make('option', { value: '' }, first), ...choices.map((c) => make('option', { value: c.value }, c.text)));
    list.disabled = !choices.length;
    if (choices.length === 1) {
      list.value = choices[0].value;
      await chose(at);
    }
  } catch (problem) {
    if (mine !== step) return;
    empty(at);
    fail(problem, () => fill(at));
  }
}

async function chose(at) {
  const { value } = $(LISTS[at].id);
  $('examples').value = '';
  if (!value) { step += 1; $('problem').hidden = true; empty(at + 1); return; }
  if (at < LISTS.length - 1) { await fill(at + 1); return; }
  step += 1;
  const mine = step;
  const place = lane;
  $('problem').hidden = true;
  $('picker').setAttribute('aria-busy', 'true');
  try {
    const car = await service.car(value);
    if (mine !== step) return;
    cars[place] = car;
    show();
  } catch (problem) {
    if (mine === step) fail(problem, () => chose(at));
  } finally {
    if (mine === step) $('picker').removeAttribute('aria-busy');
  }
}

LISTS.forEach(({ id }, at) => $(id).addEventListener('change', () => chose(at)));

function startLists() {
  $('examples').value = '';
  if ($('year').options.length > 1) {
    step += 1;
    $('year').value = '';
    $('problem').hidden = true;
    $('picker').removeAttribute('aria-busy');
    empty(1);
  } else {
    fill(0);
  }
}

$('examples').append(...examples.map((car) => make('option', { value: car.id }, car.name)));
$('examples').addEventListener('change', () => {
  const { value } = $('examples');
  const car = examples.find(({ id }) => String(id) === value);
  if (!car) return;
  cars[lane] = car;
  startLists();
  $('examples').value = value;
  show();
});
document.querySelectorAll('[data-lane]').forEach((button, i) => button.addEventListener('click', () => {
  if (lane === i) return;
  lane = i;
  startLists();
  showResults();
}));
$('remove').addEventListener('click', () => {
  cars[1] = null;
  lane = 0;
  startLists();
  show();
  document.querySelector('[data-lane="1"]').focus();
});
$('again').addEventListener('click', drive);
$('picker').addEventListener('submit', (event) => event.preventDefault());
$('costs').addEventListener('submit', (event) => event.preventDefault());

empty(0);
show();
fill(0);
startRoad();

// The road ends where the controls begin, however many lines those take.
new ResizeObserver(([entry]) => {
  document.documentElement.style.setProperty('--dash', `${entry.borderBoxSize[0].blockSize}px`);
}).observe($('picker'));
