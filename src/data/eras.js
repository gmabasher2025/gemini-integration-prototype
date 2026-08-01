// Fixed era snapshots. `year` uses astronomical-ish signed convention where
// negative = BCE (e.g. -2000 means 2000 BCE) and positive = CE.
// Antiquity/medieval snapshots are historical milestones (no reliable
// per-year borders exist that far back). From 1500 CE onward the grid is a
// strict 25-year interval, since records are dense enough to support it.

const milestoneEras = [
  { year: -2000, label: '2000 BCE' },
  { year: -1200, label: '1200 BCE' },
  { year: -600, label: '600 BCE' },
  { year: -500, label: '500 BCE' },
  { year: -200, label: '200 BCE' },
  { year: 1, label: '1 CE' },
  { year: 500, label: '500 CE' },
  { year: 800, label: '800 CE' },
  { year: 1000, label: '1000 CE' },
  { year: 1200, label: '1200 CE' },
  { year: 1300, label: '1300 CE' },
]

const modernEras = []
for (let y = 1500; y <= 2025; y += 25) {
  modernEras.push({ year: y, label: y === 2025 ? '2025 (Present)' : `${y} CE` })
}

export const eras = [...milestoneEras, ...modernEras]

export function formatYear(year) {
  if (year < 0) return `${Math.abs(year)} BCE`
  if (year === 2025) return '2025 CE (Present)'
  return `${year} CE`
}
