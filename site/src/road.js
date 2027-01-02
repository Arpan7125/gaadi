import * as THREE from 'three';

const KM = 4.6; // length of one kilometre on this road
const LANES = [2.1, -2.1];
const SKY = '#0e3b43';
const PAINT = ['#ffb32c', '#f2f5f3'];
const STONES = 46;

/** A rounded shell from a side view: [x, y] points, pulled `wide` across the car. */
function pulled(points, wide, round = 0.1) {
  const shape = new THREE.Shape(points.map(([x, y]) => new THREE.Vector2(x, y)));
  const geometry = new THREE.ExtrudeGeometry(shape, { depth: wide - round * 2, bevelThickness: round, bevelSize: round, bevelSegments: 4 });
  return geometry.translate(0, 0, -(wide - round * 2) / 2);
}

// Side views with the front bumper at x = 0. `glass` is the cabin, `roof` lies on top of it.
const BODIES = {
  saloon: {
    axles: [-0.85, -3.5], wheel: 0.34,
    shell: [[-0.1, 0.35], [-0.12, 0.66], [-1.2, 0.86], [-3.6, 0.9], [-4.3, 0.84], [-4.35, 0.4]],
    glass: [[-1.25, 0.85], [-2, 1.36], [-3.1, 1.38], [-3.85, 0.88]],
    roof: [[-2.02, 1.37], [-3.08, 1.39], [-3.08, 1.42], [-2.05, 1.41]],
  },
  suv: {
    axles: [-0.85, -3.45], wheel: 0.4,
    shell: [[-0.1, 0.45], [-0.12, 0.92], [-1.1, 1.05], [-4.2, 1.08], [-4.25, 0.5]],
    glass: [[-1.2, 1.04], [-1.75, 1.66], [-4, 1.66], [-4.15, 1.08]],
    roof: [[-1.78, 1.67], [-4, 1.67], [-4, 1.73], [-1.82, 1.72]],
  },
  pickup: {
    axles: [-1, -4.3], wheel: 0.48,
    shell: [[-0.1, 0.6], [-0.12, 1.14], [-1.5, 1.24], [-5.4, 1.2], [-5.45, 0.62]],
    glass: [[-1.55, 1.22], [-2.1, 1.84], [-3.4, 1.84], [-3.5, 1.24]],
    roof: [[-2.13, 1.85], [-3.38, 1.85], [-3.38, 1.91], [-2.16, 1.9]],
  },
  van: {
    axles: [-0.85, -3.7], wheel: 0.38,
    shell: [[-0.1, 0.42], [-0.14, 0.86], [-0.9, 1.06], [-4.6, 1.1], [-4.65, 0.46]],
    glass: [[-0.95, 1.05], [-1.7, 1.78], [-4.45, 1.8], [-4.55, 1.1]],
    roof: [[-1.73, 1.79], [-4.44, 1.81], [-4.44, 1.87], [-1.77, 1.84]],
  },
};

function buildCar(kind, paint) {
  const { axles, wheel: r, shell, glass, roof } = BODIES[kind];
  const materials = {
    paint: new THREE.MeshPhysicalMaterial({ color: paint, roughness: 0.38, clearcoat: 1, clearcoatRoughness: 0.12 }),
    glass: new THREE.MeshPhysicalMaterial({ color: '#0a1f24', roughness: 0.12, metalness: 0.3 }),
    tyre: new THREE.MeshStandardMaterial({ color: '#12191b', roughness: 0.85 }),
    rim: new THREE.MeshStandardMaterial({ color: '#c9d3d2', roughness: 0.35, metalness: 0.6 }),
    front: new THREE.MeshBasicMaterial({ color: '#fff6da' }),
    back: new THREE.MeshBasicMaterial({ color: '#d5382b' }),
  };
  const car = new THREE.Group();
  const add = (geometry, material, x = 0, y = 0, z = 0, parent = car) => {
    const mesh = new THREE.Mesh(geometry, material);
    mesh.position.set(x, y, z);
    mesh.castShadow = true;
    parent.add(mesh);
    return mesh;
  };
  add(pulled(shell, 1.84, 0.1), materials.paint);
  add(pulled(glass, 1.6, 0.06), materials.glass);
  add(pulled(roof, 1.5, 0.04), materials.paint);
  // The posts between the windows.
  const middle = (glass[1][0] + glass[2][0]) / 2;
  const high = glass[1][1] - glass[0][1];
  add(new THREE.BoxGeometry(0.1, high, 1.63), materials.paint, middle, glass[0][1] + high / 2);
  if (kind === 'pickup') add(new THREE.BoxGeometry(1.65, 0.06, 1.5), materials.tyre, -4.5, 1.3);
  const [[, low], [, top]] = [shell[0], shell[1]];
  const back = shell.at(-1)[0];
  for (const side of [-1, 1]) {
    add(new THREE.BoxGeometry(0.1, 0.13, 0.42), materials.front, -0.06, top - 0.1, side * 0.62);
    add(new THREE.BoxGeometry(0.1, 0.14, 0.34), materials.back, back - 0.06, top - 0.1, side * 0.68);
    add(new THREE.BoxGeometry(0.16, 0.12, 0.2), materials.paint, glass[0][0] - 0.2, glass[0][1] + 0.12, side * 0.98);
  }
  add(new THREE.BoxGeometry(0.1, 0.16, 1), materials.tyre, -0.03, low + 0.02);

  const wheels = [];
  for (const x of axles) {
    for (const side of [-1, 1]) {
      const wheel = new THREE.Group();
      wheel.position.set(x, r, side * 0.84);
      add(new THREE.CylinderGeometry(r, r, 0.26, 32).rotateX(Math.PI / 2), materials.tyre, 0, 0, 0, wheel);
      add(new THREE.CylinderGeometry(r * 0.62, r * 0.62, 0.28, 24).rotateX(Math.PI / 2), materials.rim, 0, 0, 0, wheel);
      for (let i = 0; i < 5; i += 1) {
        const a = (i / 5) * Math.PI * 2;
        add(new THREE.BoxGeometry(r * 0.3, r * 0.16, 0.3), materials.tyre, Math.cos(a) * r * 0.38, Math.sin(a) * r * 0.38, 0, wheel).rotation.z = a;
      }
      car.add(wheel);
      wheels.push(wheel);
    }
  }
  return { car, wheels, r };
}

function stoneFace(words) {
  const canvas = document.createElement('canvas');
  canvas.width = 128;
  canvas.height = 128;
  const ctx = canvas.getContext('2d');
  ctx.fillStyle = '#132326';
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  ctx.font = '800 82px "Overpass Variable", Arial, sans-serif';
  ctx.fillText(words, 64, 56);
  ctx.font = '700 30px "Overpass Variable", Arial, sans-serif';
  ctx.fillText('km', 64, 108);
  const texture = new THREE.CanvasTexture(canvas);
  texture.colorSpace = THREE.SRGBColorSpace;
  texture.anisotropy = 4;
  return texture;
}

/** The stones beside an Indian highway: white with a round yellow top. */
function buildStones() {
  const all = new THREE.Group();
  const white = new THREE.MeshStandardMaterial({ color: '#f4f4ee', roughness: 0.8 });
  const yellow = new THREE.MeshStandardMaterial({ color: '#f7c21e', roughness: 0.7 });
  const foot = new THREE.BoxGeometry(1.7, 1.45, 0.5).translate(0, 0.72, 0);
  const top = new THREE.CylinderGeometry(0.85, 0.85, 0.5, 32, 1, false, 0, Math.PI).rotateX(-Math.PI / 2).rotateZ(Math.PI / 2).translate(0, 1.45, 0);
  for (let km = 0; km < STONES; km += 1) {
    const stone = new THREE.Group();
    const face = new THREE.Mesh(new THREE.PlaneGeometry(1.45, 1.45), new THREE.MeshBasicMaterial({ map: stoneFace(String(km)), transparent: true }));
    face.position.set(0, 0.74, 0.27);
    stone.add(new THREE.Mesh(foot, white), new THREE.Mesh(top, yellow), face);
    stone.position.set(km * KM, 0, -5.6);
    stone.traverse((part) => { part.castShadow = part !== face; });
    all.add(stone);
  }
  return all;
}

// The same numbers every time, so the country looks the same on every visit.
function dice(seed) {
  let a = seed;
  return () => {
    a = (a * 1664525 + 1013904223) >>> 0;
    return a / 4294967296;
  };
}

function buildCountry() {
  const all = new THREE.Group();
  const roll = dice(7);
  const long = (STONES + 24) * KM;
  const middle = long / 2 - 12 * KM;
  const flat = (w, d, color, x, y, z) => {
    const mesh = new THREE.Mesh(new THREE.PlaneGeometry(w, d).rotateX(-Math.PI / 2), new THREE.MeshStandardMaterial({ color, roughness: 1 }));
    mesh.position.set(x, y, z);
    mesh.receiveShadow = true;
    all.add(mesh);
  };
  flat(long + 400, 320, '#1c626a', middle, -0.03, -40);
  flat(long, 9.6, '#14292e', middle, 0, 0);
  for (const z of [-4.5, 4.5]) flat(long, 0.14, '#dfe8e6', middle, 0.01, z);
  const dashes = new THREE.InstancedMesh(new THREE.PlaneGeometry(1.9, 0.14).rotateX(-Math.PI / 2), new THREE.MeshStandardMaterial({ color: '#dfe8e6' }), Math.floor(long / 3.5));
  const at = new THREE.Matrix4();
  for (let i = 0; i < dashes.count; i += 1) dashes.setMatrixAt(i, at.makeTranslation(middle - long / 2 + i * 3.5, 0.012, 0));
  all.add(dashes);
  // A line across the road at every stone, so that a car can be read against it from any angle.
  const marks = new THREE.InstancedMesh(new THREE.PlaneGeometry(0.12, 9).rotateX(-Math.PI / 2), new THREE.MeshStandardMaterial({ color: '#8fa9ab' }), STONES);
  for (let km = 0; km < STONES; km += 1) marks.setMatrixAt(km, at.makeTranslation(km * KM, 0.014, 0));
  all.add(marks);
  // Fields
  for (let x = middle - long / 2; x < middle + long / 2;) {
    const w = 14 + roll() * 22;
    let z = -11;
    while (z > -70) {
      const d = 9 + roll() * 12;
      if (roll() > 0.3) flat(w - 1.4, d - 1.2, ['#26767a', '#19575f', '#338581', '#3f8d7c'][Math.floor(roll() * 4)], x + w / 2, -0.02, z - d / 2);
      z -= d;
    }
    x += w;
  }
  for (let x = middle - long / 2; x < middle + long / 2; x += 19) {
    for (const z of [10.5, 19.5, 29]) if (roll() > 0.25) flat(17.5, 7.6, ['#26767a', '#338581', '#3f8d7c'][Math.floor(roll() * 3)], x + 9, -0.02, z);
  }
  // Trees
  const trees = [];
  for (let i = 0; i < 330; i += 1) trees.push([middle + (roll() - 0.5) * long, -10 - roll() ** 1.5 * 62, 0.6 + roll() * 0.7]);
  const trunk = new THREE.InstancedMesh(new THREE.CylinderGeometry(0.13, 0.2, 1.6, 6), new THREE.MeshStandardMaterial({ color: '#2a2f2a' }), trees.length);
  const crown = new THREE.InstancedMesh(new THREE.IcosahedronGeometry(1.35, 2), new THREE.MeshStandardMaterial({ color: '#ffffff', roughness: 1 }), trees.length);
  const turn = new THREE.Quaternion();
  const green = new THREE.Color();
  trees.forEach(([x, z, s], i) => {
    trunk.setMatrixAt(i, at.compose(new THREE.Vector3(x, 0.7 * s, z), turn, new THREE.Vector3(s, s, s)));
    crown.setMatrixAt(i, at.compose(new THREE.Vector3(x, 2.3 * s, z), turn, new THREE.Vector3(s, s * (0.85 + roll() * 0.4), s)));
    crown.setColorAt(i, green.set(['#2f8f78', '#237c74', '#48a07c'][i % 3]));
  });
  crown.castShadow = true;
  all.add(trunk, crown);
  // Hills far behind
  const hill = new THREE.MeshBasicMaterial({ color: '#15505a', fog: false });
  for (let x = middle - long / 2; x < middle + long / 2; x += 26) {
    const mesh = new THREE.Mesh(new THREE.SphereGeometry(1, 32, 16), hill);
    mesh.scale.set(24 + roll() * 22, 7 + roll() * 12, 6);
    mesh.position.set(x + roll() * 14, -1, -112);
    all.add(mesh);
  }
  return all;
}

const ease = (t) => (t < 0.5 ? 2 * t * t : 1 - (2 - 2 * t) ** 2 / 2);

/**
 * The road. `onPlace` gets, for each car, where its sign belongs and how far it has come: `{ x, y, km }` or null.
 * It only draws while something moves.
 */
export function createRoad(holder, { still = false, onPlace, onLost }) {
  const renderer = new THREE.WebGLRenderer({ antialias: true, powerPreference: 'high-performance' });
  renderer.shadowMap.enabled = true;
  renderer.shadowMap.type = THREE.PCFShadowMap;
  holder.append(renderer.domElement);
  const scene = new THREE.Scene();
  scene.background = new THREE.Color(SKY);
  scene.fog = new THREE.Fog(SKY, 60, 190);
  scene.add(new THREE.HemisphereLight('#e6f7f5', '#4b9a96', 2.5), buildCountry(), buildStones());
  const sun = new THREE.DirectionalLight('#ffe6b8', 3.9);
  sun.castShadow = true;
  sun.shadow.mapSize.set(2048, 2048);
  sun.shadow.bias = -0.0005;
  sun.shadow.normalBias = 0.04;
  scene.add(sun, sun.target);
  const camera = new THREE.PerspectiveCamera(30, 1, 0.5, 400);

  const lines = LANES.map((z, i) => {
    const line = new THREE.Mesh(new THREE.PlaneGeometry(1, 0.55).rotateX(-Math.PI / 2).translate(0.5, 0, 0), new THREE.MeshBasicMaterial({ color: PAINT[i] }));
    line.position.set(0, 0.02, z);
    scene.add(line);
    return line;
  });

  let runs = [null, null];
  let progress = 1;
  let frame = 0;
  let last = 0;
  let lost = false;
  const spot = new THREE.Vector3();

  function draw() {
    if (lost) return;
    const { clientWidth: w, clientHeight: h } = holder;
    const live = runs.filter(Boolean);
    const most = Math.max(...live.map((run) => run.km), 1);
    runs.forEach((run, i) => {
      lines[i].visible = Boolean(run);
      if (!run) return;
      // A car with a shorter way arrives sooner.
      run.now = run.km * ease(Math.min(1, progress / (0.4 + 0.6 * (run.km / most))));
      const x = run.now * KM;
      run.car.position.x = x;
      run.wheels.forEach((wheel) => { wheel.rotation.z = -x / run.r; });
      lines[i].scale.x = Math.max(x - 0.6, 0.001);
    });
    const fronts = live.map((run) => run.now * KM);
    const first = Math.max(...fronts, 0);
    const end = Math.min(...fronts, first);
    const span = first - end;
    const mid = (first + end) / 2 - 2.2;
    if (w / h < 1.25) {
      // A narrow picture looks along the road: the slower car is close, the other one further on.
      const from = [end - 15 - span * 0.06, 14 + span * 0.05];
      const near = Math.atan2(from[1], end - 2.2 - from[0]);
      const far = Math.atan2(from[1] + LANES[0], first - 2.2 - from[0]);
      const turn = (near + far) / 2;
      camera.position.set(from[0], 5.6 + span * 0.05, from[1]);
      camera.lookAt(from[0] + Math.cos(turn) * 20, 1.6, from[1] - Math.sin(turn) * 20);
    } else {
      const half = Math.tan(THREE.MathUtils.degToRad(camera.fov / 2)) * camera.aspect;
      const away = Math.max((span / 2 + 6.5) / half, 60);
      camera.position.set(mid + away * 0.05, 2.4 + away * 0.15, away);
      camera.lookAt(mid, 1.2, -1);
    }
    const back = camera.position.z;
    scene.fog.near = back + 30 + span * 0.5;
    scene.fog.far = back + 150 + span;
    sun.position.set(mid - 22, 24, 20);
    sun.target.position.set(mid, 0, 0);
    const reachOfSun = span / 2 + 24;
    Object.assign(sun.shadow.camera, { left: -reachOfSun, right: reachOfSun, top: 24, bottom: -24, near: 1, far: 110 });
    sun.shadow.camera.updateProjectionMatrix();
    renderer.render(scene, camera);
    onPlace(runs.map((run, i) => {
      if (!run) return null;
      spot.set(run.car.position.x - 2.2, run.tall + 0.35, LANES[i]).project(camera);
      return { x: ((spot.x + 1) / 2) * w, y: ((1 - spot.y) / 2) * h, km: run.now };
    }));
  }

  function tick(now) {
    progress = Math.min(1, progress + Math.min((now - last) / 1000, 0.05) / 4.4);
    last = now;
    draw();
    frame = progress < 1 ? requestAnimationFrame(tick) : 0;
  }

  function resize() {
    const { clientWidth: w, clientHeight: h } = holder;
    if (!w || !h) return;
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 1.75));
    renderer.setSize(w, h);
    camera.aspect = w / h;
    const narrow = w / h < 1.25;
    camera.fov = narrow ? 50 : 20;
    // The words need the sky, so the road lies low in a wide picture.
    if (narrow) camera.clearViewOffset();
    else camera.setViewOffset(w, h, 0, -h * 0.25, w, h);
    camera.updateProjectionMatrix();
    draw();
  }

  new ResizeObserver(resize).observe(holder);
  renderer.domElement.addEventListener('webglcontextlost', () => { lost = true; onLost(true); });
  renderer.domElement.addEventListener('webglcontextrestored', () => { lost = false; draw(); onLost(false); });

  return {
    /** Puts up to two cars on the road, each `{ km, body }` or null, and lets them go. */
    drive(cars) {
      runs.forEach((run) => {
        if (!run) return;
        scene.remove(run.car);
        run.car.traverse((part) => { part.geometry?.dispose(); part.material?.dispose(); });
      });
      runs = cars.map((car, i) => {
        if (!car) return null;
        const run = { ...buildCar(car.body, PAINT[i]), km: car.km, now: 0, tall: { pickup: 1.9, van: 1.9, suv: 1.75, saloon: 1.45 }[car.body] };
        run.car.position.z = LANES[i];
        scene.add(run.car);
        return run;
      });
      cancelAnimationFrame(frame);
      progress = still || !runs.some(Boolean) ? 1 : 0;
      last = performance.now();
      if (progress < 1) frame = requestAnimationFrame(tick);
      else draw();
    },
  };
}
