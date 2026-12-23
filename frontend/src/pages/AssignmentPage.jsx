import { useState } from 'react';
import { Link, useOutletContext } from 'react-router-dom';
import { Icon } from '../components/Icons';
import { InviteCard } from '../components/InviteCard';
import { MemberCard } from '../components/MemberCard';
import { Screen } from '../components/Screen';
import { ErrorMessage } from '../components/ui';
import { membersApi } from '../features/members/api';
import { planApi } from '../features/plan/api';
import { useMutation } from '../lib/useMutation';
const pick = ({ name, role, confidence, dailyHours }) => ({ name, role, confidence, dailyHours });
const blank = { name: '', role: '기획', confidence: 3, dailyHours: 2 };
export function AssignmentPage() {
    const { project, members, tasks } = useOutletContext();
    const { run, busy, error } = useMutation();
    const [open, setOpen] = useState(members.length ? null : 'new');
    const [draft, setDraft] = useState(blank);
    const active = tasks.filter(task => task.status !== 'EXCLUDED');
    const unassigned = active.filter(task => task.assigneeId === null && task.status !== 'DONE');
    const needsPlan = members.length > 0 && (tasks.length === 0 || unassigned.length > 0);
    function toggle(key, value) {
        setOpen(open === key ? null : key);
        setDraft(pick(value));
    }
    async function save(event, work) {
        event.preventDefault();
        if (await run(() => work({ ...draft, name: draft.name.trim() })))
            setOpen(null);
    }
    const saveButton = <button className="secondary wide" disabled={busy || !draft.name.trim()}>저장하기</button>;
    return <Screen title="역할배정 결과" back=".." footer={needsPlan ? <button className="wide" disabled={busy} onClick={() => run(() => planApi.generate(project.id))}>{tasks.length ? '남은 작업 자동 배정하기 →' : '기본 계획 만들기 →'}</button> : members.length > 0 && <Link className="button wide" to="..">일정 보기 →</Link>}>
    <div className="section-title"><h2>{!members.length ? '함께할 팀원을 알려주세요' : tasks.length ? '이렇게 역할을 나눴어요' : '팀원 등록'}</h2><p>{!members.length || !tasks.length ? '선호 역할과 자신감을 입력하면 자동으로 배정돼요' : unassigned.length ? `담당자가 없는 작업이 ${unassigned.length}개 있어요` : '작업을 누르면 담당자를 바꿀 수 있어요'}</p></div>
    <ErrorMessage>{error}</ErrorMessage>
    <div className="stack">{members.map((member, index) => {
            const own = active.filter(task => task.assigneeId === member.id);
            return <form key={member.id} onSubmit={event => save(event, value => membersApi.update(project.id, member.id, value))}><MemberCard id={`member-${member.id}`} index={index} value={open === member.id ? draft : member} open={open === member.id} onToggle={() => toggle(member.id, member)} onChange={setDraft}>{saveButton}</MemberCard>
        <ul className="assigned">{own.map(task => <li key={task.id}><Link to={`../tasks/${task.id}`}><span>{task.title}</span>{task.roleMatched && <em>선호 역할</em>}<Icon name="next" size={16}/></Link></li>)}{own.length === 0 && tasks.length > 0 && <li className="muted">맡은 작업이 없어요</li>}</ul></form>;
        })}
      {open === 'new' ? <form onSubmit={event => save(event, value => membersApi.create(project.id, value))}><MemberCard id="new-member" index={members.length} value={draft} open onToggle={() => setOpen(null)} onChange={setDraft}>{saveButton}</MemberCard></form> : <button className="add-card" onClick={() => toggle('new', blank)}>+ 팀원 추가</button>}
      <InviteCard projectId={project.id}/>
    </div>
  </Screen>;
}
