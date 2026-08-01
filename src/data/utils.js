// Map projection: simple equirectangular, lat/lng -> SVG x/y within a 1000x520 viewBox.
export const MAP_WIDTH = 1000
export const MAP_HEIGHT = 520

export function project(lat, lng) {
  const x = ((lng + 180) / 360) * MAP_WIDTH
  const y = ((90 - lat) / 180) * MAP_HEIGHT
  return { x, y }
}

export const EXTENT_RADIUS = {
  small: 18,
  medium: 28,
  large: 40,
  vast: 56,
}

// Civilizations whose [start, end] range contains the given snapshot year.
export function civilizationsAtYear(civilizations, year) {
  return civilizations.filter((c) => year >= c.start && year <= c.end)
}

// Find the ruler in power at `year` for a civilization. Falls back to the
// nearest documented ruler (flagged as approximate) or an explicit
// "no centralized record" note rather than inventing a name.
export function getRulerAtYear(civ, year) {
  if (!civ.rulers || civ.rulers.length === 0) {
    return {
      name: null,
      note: civ.rulerNote || 'No specific ruler is reliably documented for this civilization.',
      approximate: false,
    }
  }

  const exact = civ.rulers.find((r) => year >= r.start && year <= r.end)
  if (exact) {
    return { name: exact.name, title: exact.title, reign: formatReign(exact), approximate: false }
  }

  // Nearest ruler by distance to the queried year, flagged as approximate.
  let nearest = civ.rulers[0]
  let bestDist = Infinity
  for (const r of civ.rulers) {
    const dist = year < r.start ? r.start - year : year > r.end ? year - r.end : 0
    if (dist < bestDist) {
      bestDist = dist
      nearest = r
    }
  }
  return {
    name: nearest.name,
    title: nearest.title,
    reign: formatReign(nearest),
    approximate: true,
  }
}

function formatReign(ruler) {
  const fmt = (y) => (y < 0 ? `${Math.abs(y)} BCE` : `${y} CE`)
  return `${fmt(ruler.start)} – ${fmt(ruler.end)}`
}
