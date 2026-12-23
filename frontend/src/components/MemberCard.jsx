import { stars } from '../lib/labels';
import { Avatar } from './Avatar';
import { Icon } from './Icons';
import { MemberFields } from './MemberFields';
/** 접혀 있을 때는 시안의 팀원 카드, 누르면 입력칸이 펼쳐진다. */
export function MemberCard({ id, index, value, open, onToggle, onChange, children }) {
    return <section className="card member-card" aria-label={`팀원 ${index + 1}`}>
    <button type="button" className="row" aria-expanded={open} onClick={onToggle}><Avatar name={value.name.trim()} index={index}/><span className="row-main"><strong>{value.name.trim() || '이름을 입력해 주세요'}</strong><span>{value.role} 1순위 · 자신감 <span aria-label={`5점 중 ${value.confidence}점`}>{stars(value.confidence)}</span></span></span><Icon name="next" size={20}/></button>
    {open && <div className="member-edit"><MemberFields id={id} value={value} onChange={onChange}/>{children}</div>}
  </section>;
}
