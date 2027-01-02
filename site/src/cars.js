// The same rules as Car.kt in the app, so that both show the same figures.

const KM_PER_MILE = 1.609344;
const LITRES_PER_US_GALLON = 3.785411784;

export class CarProblem extends Error {}
const strange = () => new CarProblem('The car service sent something this page doesn\'t understand.');

const text = (from, name) => (['string', 'number', 'boolean'].includes(typeof from[name]) ? String(from[name]).trim() : '');
/** The service writes 0, -1 or nothing at all where it has no figure. */
const number = (from, name) => {
  const value = Number(text(from, name));
  return Number.isFinite(value) && value > 0 ? value : null;
};
const isObject = (json) => typeof json === 'object' && json !== null && !Array.isArray(json);

/** A list of choices comes as a list, as a single object when there is only one, and as null when there are none. */
export function readChoices(json) {
  if (json === null) return [];
  if (!isObject(json) || typeof json.menuItem !== 'object' || json.menuItem === null) throw strange();
  return [json.menuItem].flat().map((item) => {
    if (!isObject(item)) throw strange();
    return { text: text(item, 'text'), value: text(item, 'value') };
  }).filter((choice) => choice.value);
}

function energyOf(kind, fuel) {
  if (kind === 'Plug-in Hybrid') return 'plug-in';
  if (fuel === 'Electricity') return 'electric';
  if (fuel === 'Diesel') return 'diesel';
  return fuel.endsWith('Gasoline') ? 'petrol' : 'other';
}

function fuelName(energy, kind, fuel, second) {
  if (energy === 'plug-in') return 'Petrol and electricity';
  if (energy === 'electric') return 'Electricity';
  if (energy !== 'petrol') return fuel;
  if (second) return `Petrol or ${second === 'E85' ? second : second.toLowerCase()}`;
  return kind === 'Hybrid' ? 'Petrol, hybrid' : 'Petrol';
}

/** One version of a car in the units used in India. Null means that the source doesn't say. */
export function readCar(json) {
  if (!isObject(json)) throw strange();
  const id = number(json, 'id');
  const year = number(json, 'year');
  if (!id || !year) throw strange();
  const kind = text(json, 'atvType');
  const fuel = text(json, 'fuelType1');
  const energy = energyOf(kind, fuel);
  // For an electric or a hydrogen car this field holds a made-up "petrol equivalent", which would only confuse.
  const burns = ['petrol', 'diesel', 'plug-in'].includes(energy);
  const litres = (name) => {
    const mpg = burns ? number(json, name) : null;
    return mpg && (mpg * KM_PER_MILE) / LITRES_PER_US_GALLON;
  };
  const per100 = energy === 'electric' || energy === 'plug-in' ? number(json, 'combE') : null;
  // In a plug-in car "range" is empty and "rangeA" holds the electric part.
  const miles = number(json, energy === 'plug-in' ? 'rangeA' : 'range');
  const grams = number(json, 'co2TailpipeGpm');
  const size = number(json, 'displ');
  const cylinders = number(json, 'cylinders');
  return {
    id,
    year,
    make: text(json, 'make'),
    model: text(json, 'model'),
    name: `${year} ${text(json, 'make')} ${text(json, 'model')}`,
    version: [
      size && `${size.toFixed(1)} L`,
      cylinders && `${Math.trunc(cylinders)} cylinders`,
      text(json, 'tCharger') && 'turbo',
      text(json, 'sCharger') && 'supercharger',
      text(json, 'evMotor'),
      text(json, 'trany'),
      text(json, 'eng_dscr'),
    ].filter(Boolean).join(', '),
    energy,
    fuel: fuelName(energy, kind, fuel, text(json, 'fuelType2')),
    kmPerLitre: litres('comb08'),
    cityKmPerLitre: litres('city08'),
    highwayKmPerLitre: litres('highway08'),
    kwhPer100Km: per100 && per100 / KM_PER_MILE,
    rangeKm: miles && Math.trunc(miles * KM_PER_MILE),
    co2PerKm: energy === 'electric' || fuel === 'Hydrogen' ? 0 : grams && Math.round(grams / KM_PER_MILE),
    drive: text(json, 'drive'),
    size: text(json, 'VClass'),
  };
}

/** How far the car gets, in km, and on what. Null where the source has no figure to work with. */
export function reach(car) {
  if (car.energy === 'electric') return car.kwhPer100Km && { km: 100 / car.kwhPer100Km, on: 'one unit (kWh) of electricity' };
  if (!car.kmPerLitre) return null;
  const on = { diesel: 'one litre of diesel', 'plug-in': 'one litre of petrol, with its battery empty' }[car.energy];
  return { km: car.kmPerLitre, on: on ?? 'one litre of petrol' };
}

/** Rupees for a month, or null where one price cannot give an honest answer. */
export function monthlyCost(car, kmPerMonth, price) {
  if (car.energy === 'petrol' || car.energy === 'diesel') return car.kmPerLitre && (kmPerMonth / car.kmPerLitre) * price;
  if (car.energy === 'electric') return car.kwhPer100Km && (kmPerMonth / 100) * car.kwhPer100Km * price;
  return null;
}

/** Which of the simple 3D bodies comes closest. */
export function bodyOf(car) {
  if (/pickup/i.test(car.size)) return 'pickup';
  if (/van/i.test(car.size)) return 'van';
  if (/sport utility|special purpose|wagon/i.test(car.size)) return 'suv';
  return 'saloon';
}

/** What somebody typed as an amount: a number, null for nothing yet, NaN for something unclear such as "103,50". */
export function readAmount(words) {
  const text = words.replace(/[₹\s]/g, '');
  if (!text) return null;
  const grouped = /^\d{1,3}(,\d{3})+(\.\d*)?$|^\d{1,2}(,\d{2})*,\d{3}(\.\d*)?$/.test(text);
  const plain = grouped ? text.replaceAll(',', '') : text;
  return /^(\d+\.?\d*|\.\d+)$/.test(plain) && Number(plain) > 0 ? Number(plain) : NaN;
}
