import { CarProblem, readCar, readChoices } from './cars.js';

const HOME = 'https://www.fueleconomy.gov/ws/rest/vehicle/';

/** The fuel economy service of the US Environmental Protection Agency. It is public and needs no key. */
export function createService(get = fetch, wait = 30_000) {
  // The lists hardly ever change, so going back must not load them again.
  const seen = new Map();

  async function load(path, query, read) {
    const url = `${HOME}${path}${query ? `?${new URLSearchParams(query)}` : ''}`;
    if (seen.has(url)) return seen.get(url);
    let answer;
    let words;
    try {
      answer = await get(url, { headers: { accept: 'application/json' }, signal: AbortSignal.timeout(wait) });
      words = await answer.text();
    } catch {
      throw new CarProblem('The car service can\'t be reached. Check your connection and try again.');
    }
    if (answer.status === 404) throw new CarProblem('This car is no longer listed.');
    if (!answer.ok) throw new CarProblem('The car service has a problem right now. Try again later.');
    let json;
    try {
      json = JSON.parse(words);
    } catch {
      throw new CarProblem('The car service sent something this page doesn\'t understand.');
    }
    const value = read(json);
    if (!Array.isArray(value) || value.length) seen.set(url, value);
    return value;
  }

  return {
    years: () => load('menu/year', null, readChoices),
    makes: (year) => load('menu/make', { year }, readChoices),
    models: (year, make) => load('menu/model', { year, make }, readChoices),
    versions: (year, make, model) => load('menu/options', { year, make, model }, readChoices),
    car: (id) => load(encodeURIComponent(id), null, readCar),
  };
}
