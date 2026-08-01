import { continents } from '../data/continents'
import { project, MAP_WIDTH, MAP_HEIGHT, EXTENT_RADIUS } from '../data/utils'

function continentPath(points) {
  return (
    points
      .map(([lat, lng], i) => {
        const { x, y } = project(lat, lng)
        return `${i === 0 ? 'M' : 'L'}${x.toFixed(1)},${y.toFixed(1)}`
      })
      .join(' ') + ' Z'
  )
}

export default function WorldMap({ activeCivs, selectedId, onSelect }) {
  return (
    <svg
      viewBox={`0 0 ${MAP_WIDTH} ${MAP_HEIGHT}`}
      className="world-map"
      role="img"
      aria-label="Stylized world map showing territories active in the selected era"
    >
      <rect x="0" y="0" width={MAP_WIDTH} height={MAP_HEIGHT} className="map-ocean" />

      <g className="map-continents">
        {continents.map((c) => (
          <path key={c.id} d={continentPath(c.points)} className="continent-shape" />
        ))}
      </g>

      <g className="map-territories">
        {activeCivs.map((civ) => {
          const { x, y } = project(civ.lat, civ.lng)
          const r = EXTENT_RADIUS[civ.extent] || 24
          const isSelected = civ.id === selectedId
          return (
            <g
              key={civ.id}
              className={`territory ${isSelected ? 'territory-selected' : ''}`}
              onClick={() => onSelect(civ.id)}
              tabIndex={0}
              role="button"
              aria-label={`${civ.name} — view details`}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault()
                  onSelect(civ.id)
                }
              }}
            >
              <circle
                cx={x}
                cy={y}
                r={r}
                fill={civ.color}
                fillOpacity={isSelected ? 0.85 : 0.55}
                stroke={civ.color}
                strokeWidth={isSelected ? 3 : 1.5}
              />
              <text x={x} y={y + r + 13} textAnchor="middle" className="territory-label">
                {civ.name}
              </text>
            </g>
          )
        })}
      </g>
    </svg>
  )
}
