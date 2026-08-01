import { getRulerAtYear } from '../data/utils'

export default function DetailPanel({ civ, year, eraLabel, onClose }) {
  if (!civ) {
    return (
      <aside className="detail-panel detail-panel-empty">
        <p>Select a territory on the map, or from the list, to see its history at this era.</p>
      </aside>
    )
  }

  const ruler = getRulerAtYear(civ, year)

  return (
    <aside className="detail-panel">
      <button className="detail-close" onClick={onClose} aria-label="Close detail panel">
        ×
      </button>

      <h2>{civ.name}</h2>
      <p className="detail-region">
        {civ.region} · active {formatYear(civ.start)} – {formatYear(civ.end)}
      </p>
      <p className="detail-era-note">Viewing: {eraLabel}</p>

      <div className="detail-ruler">
        {ruler.name ? (
          <>
            <strong>{ruler.name}</strong>
            {ruler.title ? <span className="ruler-title"> — {ruler.title}</span> : null}
            {ruler.reign ? <span className="ruler-reign"> ({ruler.reign})</span> : null}
            {ruler.approximate && (
              <p className="approx-note">
                No ruler is documented for this exact snapshot year; the nearest documented reign is shown above for context.
              </p>
            )}
          </>
        ) : (
          <p className="approx-note">{ruler.note}</p>
        )}
      </div>

      <p className="detail-overview">{civ.overview}</p>

      <div className="detail-history">
        <section>
          <h3>Politics</h3>
          <p>{civ.history.politics}</p>
        </section>
        <section>
          <h3>Religion</h3>
          <p>{civ.history.religion}</p>
        </section>
        <section>
          <h3>War</h3>
          <p>{civ.history.war}</p>
        </section>
        <section>
          <h3>Economy &amp; Trade</h3>
          <p>{civ.history.economy}</p>
        </section>
      </div>

      <p className="detail-disclaimer">
        Dates, rulers, and borders here are approximate and simplified for educational use. Where the historical
        record is uncertain or contested, this panel says so rather than asserting false precision.
      </p>
    </aside>
  )
}

function formatYear(year) {
  return year < 0 ? `${Math.abs(year)} BCE` : `${year} CE`
}
