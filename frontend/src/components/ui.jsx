import { LEVELS } from '../lib/labels';
export function LevelBadge({ level }) {
    return <span className={`level level-${level.toLowerCase()}`}><span aria-hidden="true">{LEVELS[level].emoji}</span>{LEVELS[level].label}</span>;
}
export function ErrorMessage({ children }) {
    return children ? <p className="error-message" role="alert">{children}</p> : null;
}
export function Ring({ value, level }) {
    const length = 2 * Math.PI * 32;
    return <svg className={`ring ring-${level.toLowerCase()}`} viewBox="0 0 76 76" aria-hidden="true">
    <circle cx="38" cy="38" r="32"/>
    {value > 0 && <circle cx="38" cy="38" r="32" className="ring-value" strokeDasharray={`${length * value / 100} ${length}`} transform="rotate(-90 38 38)"/>}
  </svg>;
}
/** 3점 예상 시간 입력. value의 키는 API 필드 이름과 같다. */
export function HoursFields({ value, onChange }) {
    return <fieldset className="hours"><legend>예상 시간</legend>{[['optimisticHours', '빠르면'], ['likelyHours', '보통'], ['pessimisticHours', '늦으면']].map(([field, label]) => <div key={field}><label htmlFor={field}>{label}</label><input id={field} type="number" inputMode="numeric" required min="1" max="100000" value={value[field]} onChange={event => onChange({ ...value, [field]: event.target.value === '' ? '' : Number(event.target.value) })}/></div>)}</fieldset>;
}
/** 하나만 고르는 알약 모양 선택지. */
export function Chips({ legend, name, options, value, onChange, hideLegend = false }) {
    return <fieldset className="chips"><legend className={hideLegend ? 'sr-only' : undefined}>{legend}</legend>
    {options.map(([key, label]) => <label key={key ?? 'none'} className="chip"><input type="radio" name={name} checked={value === key} onChange={() => onChange(key)}/><span>{label}</span></label>)}
  </fieldset>;
}
