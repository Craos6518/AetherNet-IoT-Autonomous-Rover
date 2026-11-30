// AetherNet E2E System - Isometric Interactive Visualization
// Build script using anatomy kit (ISO kit + inline kit)

import { writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import * as k from "../../../.claude/skills/anatomy/kit/iso-kit.mjs";
import { kitScript } from "../../../.claude/skills/anatomy/scripts/inline-kit.mjs";

const HERE = dirname(fileURLToPath(import.meta.url));
const theme = process.argv.includes("--light") ? "light" : "dark";

const WIDTH = 1400;
const HEIGHT = 900;

// --- Component Dimensions (Approximate world units, scaled) ---
const PLATE = { x: -800, y: -400, w: 1600, d: 800, r: 100 };
const PLATE_H = 20;
const FOOT_H = 10;

// MEGA 2560 (Left Node)
const MEGA = { x: -1000, y: -250, w: 100, d: 100, r: 15 };
const MEGA_H = 80;
const MEGA_TOP = -170;

// ESP32 Gateway (Center Node)
const ESP32 = { x: 0, y: -250, w: 60, d: 60, r: 10 };
const ESP32_H = 60;
const ESP32_TOP = -190;

// UNO Rover (Right Node)
const UNO = { x: 900, y: -250, w: 120, d: 80, r: 15 };
const UNO_H = 60;
const UNO_TOP = -190;

// Server Rack (Coordination Layer)
const SERVER = { x: -400, y: 150, w: 300, d: 150, r: 30 };
const SERVER_H = 120;
const SERVER_TOP = 20;

// Android Phone (Side)
const PHONE = { x: -1300, y: -100, w: 100, d: 200, r: 15 };
const PHONE_H = 220;
const PHONE_TOP = -50;

// --- Projection and Core Functions ---
const P = k.fitProjection(
  [...k.boxCorners(PLATE, -PLATE_H - FOOT_H, 0), ...k.boxCorners(MEGA, 0, MEGA_TOP), ...k.boxCorners(ESP32, 0, ESP32_TOP), ...k.boxCorners(UNO, 0, UNO_TOP), ...k.boxCorners(SERVER, 0, SERVER_TOP), ...k.boxCorners(PHONE, 0, PHONE_TOP)],
  WIDTH,
  HEIGHT,
  { pad: 50, azimuth: 56 }
);

const at = (point) => k.iso(point, P);
const S = (paths, style) => k.solidSvg(paths, style);
const L = (d, style) => k.lineSvg(d, style);
const D = (points, style) => k.dotsSvg(points, style);
const byDepth = (points) => [...points].sort((a, b) => k.depthOf([a[0], a[1], 0], P) - k.depthOf([b[0], b[1], 0], P));

// --- Helper for recess/cutouts (from desk-computer) ---
function recess({ x0, x1, z0, z1, r, depth }, y, back = "", backClass = "pc-well", inside = "") {
  const id = `pc-clip-aether-${Math.random().toString(36).substring(7)}`;
  const ring = k.roundedPlan({ x: x0, y: z0, w: x1 - x0, d: z1 - z0, r }, 6);
  const cx = (x0 + x1) / 2;
  const cz = (z0 + z1) / 2;
  const { sinA, cosA } = k.cameraOf(P);
  const tops = [];
  const sides = [[], [], [], []];
  ring.forEach(([ax, az], index) => {
    const [bx, bz] = ring[(index + 1) % ring.length];
    const length = Math.hypot(bx - ax, bz - az) || 1;
    let [nx, nz] = [(bz - az) / length, -(bx - ax) / length];
    if (nx * (cx - (ax + bx) / 2) + nz * (cz - (az + bz) / 2) < 0) [nx, nz] = [-nx, -nz];
    if (nx <= 0 && nz <= 0) return;
    const quad = k.pathOf([at([ax, y, az]), at([bx, y, bz]), at([bx, y - depth, bz]), at([ax, y - depth, az])], true);
    if (nz >= nx) tops.push(quad);
    else sides[Math.min(3, Math.max(0, Math.floor(((nx * -sinA + 1) / 2) * 4)))].push(quad);
  });
  const shape = k.roundedPlan({ x: x0, y: z0, w: x1 - x0, d: z1 - z0, r }, 8);
  return [
    `<clipPath id="${id}"><path transform="${k.sideMatrix([0, y])}" d="${shape}"/></clipPath>`,
    `<g clip-path="url(#${id})">`,
    `<path class="iso-top" d="${tops.join("")}"/>`,
    ...sides.map((d, shade) => (d.length ? `<path class="iso-shade" data-shade="${shade}" d="${d.join("")}"/>` : "")),
    `<g transform="${k.sideMatrix([0, y - depth])}"><path class="${backClass}" d="${shape}"/>${back}<path class="iso-line" data-tone="faint" d="${shape}"/></g>`,
    inside,
    `</g>`,
  ].join("");
}

// --- Component Builders ---
function plate() {
  const out = [`<path class="iso-halo" d="${k.haloOf(PLATE, -PLATE_H - FOOT_H, PLATE_H, P)}"/>`];
  for (const [x, y] of byDepth(k.corners(PLATE, 22))) {
    out.push(S(k.cylinder(x, y, 7, -PLATE_H - FOOT_H, 1.6, P, 28), { tone: "lo" }));
    out.push(S(k.cylinder(x, y, 5.4, -PLATE_H - FOOT_H + 1.6, FOOT_H - 1.6, P, 28), { tone: "mid" }));
  }
  out.push(S(k.slabOf(PLATE, -PLATE_H, PLATE_H, P, 8, 1.6), { tone: "mid" }));
  out.push(L(k.planOutline(k.insetPlan(PLATE, 5), 0, P), { tone: "lo" }));
  const screws = k.corners(PLATE, 10);
  out.push(L(screws.map(([x, y]) => k.ring(x, y, 2.2, 0, P, 16)).join(""), { tone: "lo" }));
  out.push(D(screws.map(([x, y]) => at([x, y, 0])), { size: 0.5 }));
  return out.join("");
}

function mega() {
  const out = [`<path class="iso-halo" d="${k.haloOf(MEGA, 0, 8, P)}"/>`];
  out.push(S(k.slabOf(k.insetPlan(MEGA, 3), 0, MEGA_H - 3, P, 8, 1.6), { tone: "mid" }));
  out.push(D([at([MEGA.x + 5, MEGA.y + 5, MEGA_TOP]), at([MEGA.x + MEGA.w - 5, MEGA.y + 5, MEGA_TOP])], { size: 0.45 }));
  return out.join("");
}

function esp32() {
  const out = [`<path class="iso-halo" d="${k.haloOf(ESP32, 0, 8, P)}"/>`];
  out.push(S(k.slabOf(k.insetPlan(ESP32, 3), 0, ESP32_H - 3, P, 8, 1.6), { tone: "mid" }));
  out.push(D([at([ESP32.x + 5, ESP32.y + 5, ESP32_TOP]), at([ESP32.x + ESP32.w - 5, ESP32.y + 5, ESP32_TOP])], { size: 0.45 }));
  return out.join("");
}

function uno() {
  const out = [`<path class="iso-halo" d="${k.haloOf(UNO, 0, 8, P)}"/>`];
  out.push(S(k.slabOf(k.insetPlan(UNO, 3), 0, UNO_H - 3, P, 8, 1.6), { tone: "mid" }));
  out.push(D([at([UNO.x + 5, UNO.y + 5, UNO_TOP]), at([UNO.x + UNO.w - 5, UNO.y + 5, UNO_TOP])], { size: 0.45 }));
  return out.join("");
}

function server() {
  const out = [`<path class="iso-halo" d="${k.haloOf(SERVER, 0, 8, P)}"/>`];
  out.push(S(k.slabOf(k.insetPlan(SERVER, 3), 0, SERVER_H - 3, P, 8, 1.6), { tone: "mid" }));
  out.push(D([at([SERVER.x + 5, SERVER.y + 5, SERVER_TOP]), at([SERVER.x + SERVER.w - 5, SERVER.y + 5, SERVER_TOP])], { size: 0.45 }));
  return out.join("");
}

function phone() {
  const out = [`<path class="iso-halo" d="${k.haloOf(PHONE, 0, 8, P)}"/>`];
  out.push(S(k.slabOf(k.insetPlan(PHONE, 3), 0, PHONE_H - 3, P, 8, 1.6), { tone: "mid" }));
  out.push(D([at([PHONE.x + 5, PHONE.y + 5, PHONE_TOP]), at([PHONE.x + PHONE.w - 5, PHONE.y + 5, PHONE_TOP])], { size: 0.45 }));
  return out.join("");
}

// --- Communication Links (Simplified as lines/tubes) ---
function link(start, end, type) {
  return `<path class="iso-line pc-cord" data-tone="mid" d="${k.segment(start, end, P)}"/>`;
}

// --- Scene Assembly ---
const svg = k.figureSvg({
  width: WIDTH,
  height: HEIGHT,
  label: "AetherNet E2E System: Control, Access, and Noise Filtering in Real-Time",
  body: [
    plate(),
    mega(),
    esp32(),
    uno(),
    server(),
    phone(),
    // Links
    link(at([MEGA.x + MEGA.w/2, MEGA.y + MEGA.d/2, MEGA_TOP]), at([ESP32.x + ESP32.w/2, ESP32.y + ESP32.d/2, ESP32_TOP]), "UART/MQTT"),
    link(at([ESP32.x + ESP32.w/2, ESP32.y + ESP32.d/2, ESP32_TOP]), at([UNO.x + UNO.w/2, UNO.y + UNO.d/2, UNO_TOP]), "RF nRF24L01"),
    link(at([ESP32.x + ESP32.w/2, ESP32.y + ESP32.d/2, ESP32_TOP]), at([SERVER.x + SERVER.w/2, SERVER.y + SERVER.d/2, SERVER_TOP]), "MQTT/Postgres"),
    link(at([PHONE.x + PHONE.w/2, PHONE.y + PHONE.d/2, PHONE_TOP]), at([ESP32.x + ESP32.w/2, ESP32.y + ESP32.d/2, ESP32_TOP]), "AppControl"),
  ],
});

// --- Live Script (Simulation & UI Logic) ---
const live = `
const P = ${JSON.stringify(P)};
let currentStep = 1;
const MAX_STEPS = 8;
const STEPS = [
  "Ingresar PIN 1234 en teclado 4×4 (HU-01)",
  "Validar y abrir cerrojo con servo MG90S (HU-02)",
  "Activar barrera láser KY-008 + LDR (HU-02)",
  "Interrumpir haz láser y disparar alerta",
  "Pilotar Rover UNO vía Joystick 20 Hz (RF) (HU-05)",
  "Detectar obstáculo/abismo con HC-SR04 y TCRT5000",
  "Activar Fail-Safe de 500 ms (HU-04)",
  "Suavizar telemetría con filtro EMA α=0.2 (HU-03)"
];

// Persist mode preference
const LS_MODE_KEY = "aethernet-mode";
const LS_STEP_KEY = "aethernet-step";
let savedMode = localStorage.getItem(LS_MODE_KEY);
let animating = savedMode === "auto";
let speedFactor = 1; // ×1 normal, ×2 fast

// Load saved step
let savedStep = parseInt(localStorage.getItem(LS_STEP_KEY) || "1", 10);
if (savedStep >= 1 && savedStep <= MAX_STEPS) currentStep = savedStep;

function simulateAetherNet(elapsedMs, config, initialState) {
  const state = { ...initialState };
  // Simple deterministic state machine for demo
  const stepDuration = 1500;
  const stepIndex = Math.floor(elapsedMs / stepDuration) % MAX_STEPS;
  state.activeStep = stepIndex + 1;
  state.accessState = (stepIndex >= 1) ? "ABIERTO" : "BLOQUEADO";
  state.servoAngle = (stepIndex >= 1) ? 90 : 0;
  state.laserStatus = (stepIndex >= 2) ? "INTACTO" : "OFF";
  if (stepIndex >= 3) state.laserStatus = "INTERRUMPIDO";
  state.distance = (stepIndex >= 5) ? 15 : 100;
  state.rfTime = (stepIndex >= 4) ? 8 : 50;
  state.failSafe = (stepIndex >= 6) ? "ACTIVO" : "DETENIDO";
  state.noiseReduction = (stepIndex >= 7) ? 0.95 : 0.5;
  state.mqttLat = 45;
  state.wifiLat = 8;
  return state;
}

const stage = document.querySelector(".iso-stage");
const readout = document.querySelector("[data-readout]");
const status = document.querySelector("[data-status]");
const stepButtons = document.querySelectorAll(".step-btn");
const kpiAccess = document.querySelector("[data-kpi-access]");
const kpiLaser = document.querySelector("[data-kpi-laser]");
const kpiMqtt = document.querySelector("[data-kpi-mqtt]");
const kpiRf = document.querySelector("[data-kpi-rf]");
const kpiDist = document.querySelector("[data-kpi-dist]");
const kpiFailsafe = document.querySelector("[data-kpi-failsafe]");
const kpiEma = document.querySelector("[data-kpi-ema]");
const kpiArch = document.querySelector("[data-kpi-arch]");

let lastTime = 0;
let animating = false;

function updateUI(state) {
  readout.textContent = \`Step \${state.activeStep} / \${MAX_STEPS} · \${STEPS[state.activeStep - 1]}\`;
  status.textContent = animating ? "AUTOMÁTICO" : "MANUAL";
  kpiAccess.textContent = \`\${state.accessState} (\${state.servoAngle}°)\`;
  kpiLaser.textContent = state.laserStatus;
  kpiMqtt.textContent = \`\${state.mqttLat} ms\`;
  kpiRf.textContent = \`\${state.rfTime} ms\`;
  kpiDist.textContent = \`\${state.distance} cm\`;
  kpiFailsafe.textContent = state.failSafe;
  kpiEma.textContent = \`\${Math.round(state.noiseReduction * 100)}%\`;
  kpiArch.textContent = "100% FOSS / Offline-First";

  stepButtons.forEach((btn, i) => {
    btn.classList.toggle("completed", i < state.activeStep - 1);
    btn.classList.toggle("current", i === state.activeStep - 1);
    btn.disabled = i > state.activeStep - 1;
  });
}

function loop(now) {
  const elapsed = now - lastTime;
  const newState = simulateAetherNet(elapsed, {}, { activeStep: 1 });
  updateUI(newState);
  if (animating) requestAnimationFrame(loop);
  else lastTime = now;
}

stepButtons.forEach((btn, i) => {
  btn.addEventListener("click", () => {
    if (i > currentStep - 1) return;
    currentStep = i + 1;
    updateUI(simulateAetherNet(0, {}, { activeStep: currentStep }));
  });
});

// Speed badge element
const speedBadge = document.createElement("span");
speedBadge.className = "speed-badge";
speedBadge.textContent = "×1";
speedBadge.style.cssText = "margin-left:8px;padding:2px 6px;background:var(--anatomy-blue);color:white;border-radius:4px;font-size:10px;font-weight:bold;";

// Add speed badge to auto label
const autoLabel = document.querySelector('[data-auto]')?.parentElement;
if (autoLabel) autoLabel.appendChild(speedBadge);

const speedSelect = document.createElement("select");
speedSelect.style.cssText = "margin-left:8px;padding:2px 6px;border:1px solid var(--anatomy-mid);background:var(--anatomy-face);color:var(--anatomy-text);border-radius:4px;font-size:10px;";
speedSelect.innerHTML = '<option value="1">×1</option><option value="2">×2</option>';
speedSelect.addEventListener("change", (e) => { speedFactor = parseInt(e.target.value, 10); speedBadge.textContent = "×" + speedFactor; });
if (autoLabel) autoLabel.appendChild(speedSelect);

// Load saved speed
const savedSpeed = parseInt(localStorage.getItem("aethernet-speed") || "1", 10);
if (savedSpeed === 1 || savedSpeed === 2) { speedFactor = savedSpeed; speedBadge.textContent = "×" + speedFactor; speedSelect.value = speedFactor; }

function saveState() {
  localStorage.setItem(LS_MODE_KEY, animating ? "auto" : "manual");
  localStorage.setItem(LS_STEP_KEY, String(currentStep));
  localStorage.setItem("aethernet-speed", String(speedFactor));
}

document.querySelector("[data-auto]").addEventListener("click", () => {
  animating = !animating;
  saveState();
  if (animating) { lastTime = performance.now(); requestAnimationFrame(loop); }
});

document.querySelector("[data-reset]").addEventListener("click", () => {
  animating = false;
  currentStep = 1;
  saveState();
  updateUI(simulateAetherNet(0, {}, { activeStep: 1 }));
});

stepButtons.forEach((btn, i) => {
  btn.addEventListener("click", () => {
    if (i > currentStep - 1) return;
    currentStep = i + 1;
    saveState();
    updateUI(simulateAetherNet(0, {}, { activeStep: currentStep }));
  });
});

// Initial
updateUI(simulateAetherNet(0, {}, { activeStep: currentStep }));
`;

// Steps array for the template (shared with live)
const STEPS_TEMPLATE = [
  "Ingresar PIN 1234 en teclado 4×4 (HU-01)",
  "Validar y abrir cerrojo con servo MG90S (HU-02)",
  "Activar barrera láser KY-008 + LDR (HU-02)",
  "Interrumpir haz láser y disparar alerta",
  "Pilotar Rover UNO vía Joystick 20 Hz (RF) (HU-05)",
  "Detectar obstáculo/abismo con HC-SR04 y TCRT5000",
  "Activar Fail-Safe de 500 ms (HU-04)",
  "Suavizar telemetría con filtro EMA α=0.2 (HU-03)"
];

// Custom CSS for UI components
const CUSTOM_CSS = `
<style>
.iso-stage {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 24px;
  align-items: start;
}
.controls-panel {
  position: sticky;
  top: 24px;
  background: var(--anatomy-card);
  border: 1px solid var(--anatomy-mid);
  border-radius: 12px;
  padding: 16px;
  max-height: calc(100vh - 48px);
  overflow-y: auto;
}
.step-selector h3 {
  margin: 0 0 12px;
  font-size: 14px;
  color: var(--anatomy-strong);
  text-transform: uppercase;
  letter-spacing: 0.08em;
}
.mode-toggle {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  font-size: 12px;
  color: var(--anatomy-text);
}
.mode-toggle label {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}
.steps {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.step-btn {
  text-align: left;
  padding: 10px 12px;
  background: var(--anatomy-face);
  border: 1px solid var(--anatomy-mid);
  border-radius: 8px;
  color: var(--anatomy-text);
  font-size: 11px;
  line-height: 1.4;
  cursor: pointer;
  transition: all 0.2s var(--anatomy-ease);
}
.step-btn:hover:not(:disabled) {
  border-color: var(--anatomy-hi);
  background: var(--anatomy-top);
}
.step-btn.current {
  border-color: var(--anatomy-blue);
  background: var(--anatomy-shade-1);
  color: var(--anatomy-blue);
}
.step-btn.completed {
  opacity: 0.5;
  border-color: var(--anatomy-lo);
  color: var(--anatomy-muted);
}
.step-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}
.reset-btn {
  margin-top: 16px;
  width: 100%;
  padding: 10px;
  background: var(--anatomy-red);
  border: none;
  border-radius: 8px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
}
.reset-btn:hover { opacity: 0.9; }

.kpi-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
  margin-top: 24px;
  padding: 16px;
  background: var(--anatomy-card);
  border: 1px solid var(--anatomy-mid);
  border-radius: 12px;
}
.kpi {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 8px 12px;
  background: var(--anatomy-face);
  border-radius: 8px;
}
.kpi .label {
  font-size: 10px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: var(--anatomy-muted);
}
.kpi .value {
  font-size: 13px;
  font-weight: 600;
  color: var(--anatomy-strong);
  font-family: var(--anatomy-mono);
}

.principle-banner {
  margin-top: 24px;
  padding: 16px 20px;
  background: linear-gradient(90deg, var(--anatomy-shade-1), var(--anatomy-shade-0));
  border: 1px solid var(--anatomy-lo);
  border-radius: 12px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--anatomy-text);
}
.principle-banner strong {
  color: var(--anatomy-green);
  display: block;
  margin-bottom: 8px;
}

@media (max-width: 1000px) {
  .iso-stage {
    grid-template-columns: 1fr;
  }
  .controls-panel {
    position: static;
    max-height: none;
  }
}
</style>
`;

const body = k.plateHtml({
  fig: "Fig 3",
  title: "AetherNet E2E System",
  hint: "Click numbered steps (1-8) to advance. Auto mode runs continuous loop.",
  readout: "Step 1 / 8 · Ingresar PIN 1234 en teclado 4×4 (HU-01)",
  keys: [
    { mark: "lit", label: "E2E Control: Local processing, light comms, EMA filtering" },
    { mark: "raised", label: "Isometric representation of hardware and data flow" },
  ],
  caption:
    "AetherNet combines Edge (MEGA/UNO) for immediate, deterministic control (access/fail-safe) with light, cloud-less communication (MQTT/RF) and statistical signal processing (EMA) for real-time, low-noise telemetry.",
  body: CUSTOM_CSS + `<div class="iso-stage" tabindex="0" role="group" aria-label="AetherNet E2E simulation">
    <div class="controls-panel">
      <div class="step-selector">
        <h3>Flujo Operativo</h3>
        <div class="mode-toggle">
          <label><input type="radio" name="mode" checked> MANUAL</label>
          <label class="auto-label"><input type="radio" name="mode" data-auto> AUTOMÁTICO <span class="speed-badge-placeholder"></span></label>
        </div>
        <div class="steps">
          ${STEPS_TEMPLATE.map((s, i) => `<button class="step-btn" data-step="${i+1}">${i+1}. ${s}</button>`).join("")}
        </div>
        <button class="reset-btn" data-reset>Reiniciar Sistema</button>
      </div>
    </div>
    ${svg}
    <div class="kpi-row">
      <div class="kpi"><span class="label">ESTADO ACCESO</span><span class="value" data-kpi-access>BLOQUEADO (0°)</span></div>
      <div class="kpi"><span class="label">BARRERA LÁSER</span><span class="value" data-kpi-laser>INTACTO</span></div>
      <div class="kpi"><span class="label">LATENCIA MQTT</span><span class="value" data-kpi-mqtt>45 ms</span></div>
      <div class="kpi"><span class="label">LATENCIA RF</span><span class="value" data-kpi-rf>8 ms</span></div>
      <div class="kpi"><span class="label">DISTANCIA HC-SR04</span><span class="value" data-kpi-dist>100 cm</span></div>
      <div class="kpi"><span class="label">FAIL-SAFE ROVER</span><span class="value" data-kpi-failsafe>DETENIDO</span></div>
      <div class="kpi"><span class="label">REDUCCIÓN RUIDO (EMA)</span><span class="value" data-kpi-ema>50%</span></div>
      <div class="kpi"><span class="label">ARQUITECTURA</span><span class="value" data-kpi-arch>100% FOSS / Offline-First</span></div>
    </div>
    <div class="principle-banner">
      <strong>Principio clave:</strong> Un sistema ciberfísico robusto combina procesamiento local determinista (Edge), comunicación ligera sin nube (MQTT/RF) y filtrado estadístico (EMA) para reaccionar en milisegundos sin falsos positivos.
    </div>
    <div class="status-bar" style="margin-top:12px;padding:8px 16px;background:var(--anatomy-face);border:1px solid var(--anatomy-mid);border-radius:8px;font-size:12px;color:var(--anatomy-muted);font-family:var(--anatomy-mono);">
      Modo: <span data-status>MANUAL</span>
    </div>
  </div>`,
});

writeFileSync(join(HERE, theme === "light" ? "anatomy-aethernet-light.html" : "anatomy-aethernet.html"), k.pageHtml({ title: "AetherNet E2E System", theme, body, script: kitScript() + live }));
console.log("wrote", theme === "light" ? "anatomy-aethernet-light.html" : "anatomy-aethernet.html");