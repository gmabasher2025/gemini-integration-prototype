# Power Through Time

An interactive, educational map of how political power was distributed across the world over
roughly the last 4,000 years. Move the timeline slider through fixed era snapshots (sparse in
antiquity, every 25 years from 1500 CE onward) to see how major kingdoms, empires, and
civilizations rose and fell. Click a territory to open a detail panel with its ruler at that
snapshot, a brief overview, and a short history organized under Politics, Religion, War, and
Economy & Trade.

Built with Vite + React and plain component state — no backend, no router, no state library, no
GeoJSON. The map is a hand-stylized SVG, not a GIS-accurate projection.

## Data honesty

This is a curated visualization of ~50 significant civilizations, not an exhaustive gazetteer.
Content reflects well-established historical knowledge. Where a ruler, border, or detail isn't
reliably documented (e.g. the Indus Valley Civilization, or early Ghana Empire kings), the detail
panel says so explicitly rather than inventing specifics. All dates and figures are approximate
and simplified for educational use.

## Run locally

```bash
npm install
npm run dev
```

Then open the printed local URL (typically http://localhost:5173).

## Build

```bash
npm run build
```

---

Note: this repository also contains an unrelated Android project scaffold (`app/`, `assets/`,
Gradle files) from an earlier, separate project. It was left untouched — this README and the
`src/`, `index.html`, and `package.json` files describe the new web app only.
