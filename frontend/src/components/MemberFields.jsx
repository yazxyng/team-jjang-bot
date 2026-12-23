import { ROLES } from '../lib/labels';
/** 선호 역할과 자신감, 하루에 쓸 수 있는 시간 입력. id는 한 화면에서 겹치지 않아야 한다. */
export function MemberFields({ id, value, onChange }) {
    const set = (field) => (event) => onChange({ ...value, [field]: event.target.value });
    return <div className="member-fields">
    <div><label htmlFor={`${id}-name`}>이름</label><input id={`${id}-name`} required maxLength={50} value={value.name} onChange={set('name')} placeholder="예: 김민준"/></div>
    <div><label htmlFor={`${id}-role`}>선호 역할</label><select id={`${id}-role`} value={value.role} onChange={set('role')}>{(ROLES.includes(value.role) ? ROLES : [value.role, ...ROLES]).map(role => <option key={role}>{role}</option>)}</select></div>
    <fieldset className="stars"><legend>자신감</legend><div>{[1, 2, 3, 4, 5].map(star => <label key={star} className={star <= value.confidence ? 'on' : ''}>
      <input type="radio" name={`${id}-confidence`} checked={value.confidence === star} onChange={() => onChange({ ...value, confidence: star })}/><span aria-hidden="true">★</span><span className="sr-only">{star}점</span></label>)}</div></fieldset>
    <div><label htmlFor={`${id}-hours`}>하루 가능 시간</label><select id={`${id}-hours`} value={value.dailyHours} onChange={event => onChange({ ...value, dailyHours: Number(event.target.value) })}>{Array.from({ length: 12 }, (_, index) => index + 1).map(hour => <option key={hour} value={hour}>{hour}시간</option>)}</select></div>
  </div>;
}
