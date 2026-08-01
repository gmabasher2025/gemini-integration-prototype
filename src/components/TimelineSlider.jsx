import { eras } from '../data/eras'

export default function TimelineSlider({ eraIndex, onChange }) {
  const current = eras[eraIndex]

  return (
    <div className="timeline">
      <div className="timeline-current">{current.label}</div>
      <input
        type="range"
        min={0}
        max={eras.length - 1}
        step={1}
        value={eraIndex}
        onChange={(e) => onChange(Number(e.target.value))}
        className="timeline-slider"
        aria-label="Select era"
      />
      <div className="timeline-ticks">
        {eras.map((era, i) => (
          <button
            key={era.year}
            type="button"
            className={`timeline-tick ${i === eraIndex ? 'timeline-tick-active' : ''}`}
            style={{ left: `${(i / (eras.length - 1)) * 100}%` }}
            onClick={() => onChange(i)}
            title={era.label}
            aria-label={`Jump to ${era.label}`}
          />
        ))}
      </div>
      <div className="timeline-endpoints">
        <span>{eras[0].label}</span>
        <span>{eras[eras.length - 1].label}</span>
      </div>
    </div>
  )
}
