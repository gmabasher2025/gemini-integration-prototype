import { useMemo, useState } from 'react'
import WorldMap from './components/WorldMap.jsx'
import TimelineSlider from './components/TimelineSlider.jsx'
import DetailPanel from './components/DetailPanel.jsx'
import { eras } from './data/eras'
import { civilizations } from './data/civilizations'
import { civilizationsAtYear } from './data/utils'

export default function App() {
  const [eraIndex, setEraIndex] = useState(9) // default to 1500 CE
  const [selectedId, setSelectedId] = useState(null)

  const era = eras[eraIndex]
  const activeCivs = useMemo(() => civilizationsAtYear(civilizations, era.year), [era.year])

  const selectedCiv = activeCivs.find((c) => c.id === selectedId) || null

  function handleEraChange(index) {
    setEraIndex(index)
    // Deselect only if the current selection isn't active in the new era.
    const stillActive = civilizationsAtYear(civilizations, eras[index].year).some((c) => c.id === selectedId)
    if (!stillActive) setSelectedId(null)
  }

  return (
    <div className="app">
      <header className="app-header">
        <h1>Power Through Time</h1>
        <p className="app-subtitle">
          A stylized map of major kingdoms, empires, and civilizations across ~4,000 years of world history.
        </p>
      </header>

      <TimelineSlider eraIndex={eraIndex} onChange={handleEraChange} />

      <main className="app-main">
        <div className="map-column">
          <WorldMap activeCivs={activeCivs} selectedId={selectedId} onSelect={setSelectedId} />
          <div className="civ-list">
            <h3>Active at this era ({activeCivs.length})</h3>
            <ul>
              {activeCivs.map((c) => (
                <li key={c.id}>
                  <button
                    className={c.id === selectedId ? 'civ-list-item-active' : ''}
                    onClick={() => setSelectedId(c.id)}
                  >
                    <span className="civ-swatch" style={{ background: c.color }} />
                    {c.name}
                  </button>
                </li>
              ))}
              {activeCivs.length === 0 && <li className="civ-list-empty">No curated entries for this era yet.</li>}
            </ul>
          </div>
        </div>

        <DetailPanel civ={selectedCiv} year={era.year} eraLabel={era.label} onClose={() => setSelectedId(null)} />
      </main>

      <footer className="app-footer">
        Educational, portfolio project. Content is drawn from well-established historical knowledge and simplified
        for clarity — not a substitute for academic sources, and not GIS-accurate.
      </footer>
    </div>
  )
}
