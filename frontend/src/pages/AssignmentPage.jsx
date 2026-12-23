import { useState } from 'react';
import { Link, useOutletContext } from 'react-router-dom';
import { MemberFields } from '../components/MemberFields';
import { ErrorMessage } from '../components/ui';
import { membersApi } from '../features/members/api';
import { planApi } from '../features/plan/api';
import { useMutation } from '../lib/useMutation';
const blank = { name: '', role: '기획', confidence: 3, dailyHours: 2 };
function EditMember({ member, busy, onSave }) {
    // 기존에 자유롭게 입력한 역할도 그대로 고를 수 있어야 한다.
    const [value, setValue] = useState({ name: member.name, role: member.role, confidence: member.confidence, dailyHours: member.dailyHours });
    return <details className="edit"><summary>정보 수정</summary><form onSubmit={event => { event.preventDefault(); onSave(value); }}><MemberFields id={`edit-${member.id}`} value={value} onChange={setValue}/><button className="secondary" disabled={busy}>저장하기</button></form></details>;
}
export function AssignmentPage() {
    const { project, members, tasks } = useOutletContext();
    const { run, busy, error } = useMutation();
    const [member, setMember] = useState(blank);
    const active = tasks.filter(task => task.status !== 'EXCLUDED');
    const unassigned = active.filter(task => task.assigneeId === null && task.status !== 'DONE');
    async function addMember(event) {
        event.preventDefault();
        if (await run(() => membersApi.create(project.id, { ...member, name: member.name.trim() })))
            setMember(blank);
    }
    return <div className="narrow">
    <div className="section-heading"><div><h2>{members.length ? '이렇게 역할을 나눴어요' : '함께할 팀원을 알려주세요'}</h2><p>담당자는 작업을 눌러 언제든 바꿀 수 있어요</p></div></div>
    <ErrorMessage>{error}</ErrorMessage>
    {(unassigned.length > 0 || tasks.length === 0) && members.length > 0 && <section className="panel notice"><p>{tasks.length ? `담당자가 없는 작업이 ${unassigned.length}개 있어요.` : '아직 작업이 없어요. 유형에 맞는 기본 작업을 만들어 드릴게요.'}</p><button disabled={busy} onClick={() => run(() => planApi.generate(project.id))}>{tasks.length ? '자동으로 배정하기' : '기본 계획 만들기'}</button></section>}
    {members.map(person => {
            const own = active.filter(task => task.assigneeId === person.id);
            const hours = own.reduce((sum, task) => sum + task.remainingHours, 0);
            return <section className="panel person" key={person.id}>
        <header><span className="avatar" aria-hidden="true">{person.name.slice(0, 1)}</span><div><h3>{person.name}</h3><p>{person.role} · 자신감 <span aria-label={`5점 중 ${person.confidence}점`}>{'★'.repeat(person.confidence)}{'☆'.repeat(5 - person.confidence)}</span> · 하루 {person.dailyHours}시간</p></div><strong>남은 {Math.round(hours)}시간</strong></header>
        {own.length ? <ul>{own.map(task => <li key={task.id}><Link to={`../tasks/${task.id}`}>{task.title}</Link>{task.roleMatched ? <span className="tag">선호 역할</span> : <span className="tag gray">{task.category || '분야 없음'}</span>}</li>)}</ul> : <p className="muted">맡은 작업이 없어요.</p>}
        <EditMember member={person} busy={busy} onSave={value => run(() => membersApi.update(project.id, person.id, { ...value, name: value.name.trim() }))}/>
      </section>;
        })}
    <Link className="button wide submit" to="..">일정 보기 →</Link>
    <details className="panel form-panel" open={members.length === 0}><summary>팀원 추가</summary><form onSubmit={addMember}><MemberFields id="new-member" value={member} onChange={setMember}/><button disabled={busy}>추가하기</button></form></details>
  </div>;
}
