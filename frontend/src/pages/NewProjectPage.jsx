import { useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Icon } from '../components/Icons';
import { MemberCard } from '../components/MemberCard';
import { Robot } from '../components/Robot';
import { Screen } from '../components/Screen';
import { Chips, ErrorMessage } from '../components/ui';
import { planApi } from '../features/plan/api';
import { errorMessage } from '../lib/http';
import { formatFullDate, PROJECT_TYPES } from '../lib/labels';
const newMember = (key) => ({ key, name: '', role: '기획', confidence: 3, dailyHours: 2 });
export function NewProjectPage() {
    const navigate = useNavigate();
    const nextKey = useRef(1);
    const [name, setName] = useState('');
    const [deadline, setDeadline] = useState('');
    const [type, setType] = useState('CONTEST');
    const [members, setMembers] = useState([newMember(0)]);
    const [open, setOpen] = useState(0);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');
    const today = new Date();
    const minimum = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
    function addMember() {
        const member = newMember(nextKey.current++);
        setMembers(list => [...list, member]);
        setOpen(member.key);
    }
    function openPicker(event) {
        try { event.currentTarget.showPicker(); }
        catch { /* 지원하지 않는 브라우저는 기본 날짜 입력을 쓴다. */ }
    }
    async function submit(event) {
        event.preventDefault();
        const unnamed = members.find(member => !member.name.trim());
        if (unnamed) {
            setOpen(unnamed.key);
            setError('팀원 이름을 모두 입력해 주세요.');
            return;
        }
        setBusy(true);
        setError('');
        try {
            const project = await planApi.setup({ name: name.trim(), description: '', deadline, type,
                members: members.map(({ name: memberName, role, confidence, dailyHours }) => ({ name: memberName.trim(), role, confidence, dailyHours })) });
            navigate(`/projects/${project.id}/assignment`);
        }
        catch (caught) {
            setError([errorMessage(caught), ...Object.values(caught.fields || {})].join(' '));
            setBusy(false);
        }
    }
    return <Screen title="프로젝트 등록" footer={<><ErrorMessage>{error}</ErrorMessage><button type="submit" form="new-project" className="wide" disabled={busy}>{busy ? '역할을 나누는 중…' : '역할 자동 배정하기 →'}</button></>}>
    <div className="hero"><span className="hero-robot"><Robot/></span><h2>새 프로젝트를 시작해볼까요?</h2><p>공모전이든 과제든, 팀장봇이 계획부터<br/>위기 대응까지 함께해요.</p></div>
    <form id="new-project" onSubmit={submit}>
      <section className="card form-card">
        <label htmlFor="name">프로젝트 제목</label><input id="name" required maxLength={100} value={name} onChange={event => setName(event.target.value)} placeholder="예: 고등학생 AI·SW 공모전 출품작"/>
        <label htmlFor="deadline">마감일</label><div className="date-field"><Icon name="calendar" size={20}/><span className={deadline ? '' : 'placeholder'} aria-hidden="true">{deadline ? formatFullDate(deadline) : '날짜를 선택해 주세요'}</span><Icon name="next" size={18}/><input id="deadline" type="date" required min={minimum} value={deadline} onClick={openPicker} onChange={event => setDeadline(event.target.value)}/></div>
        <Chips legend="유형" name="type" options={Object.entries(PROJECT_TYPES)} value={type} onChange={setType}/>
      </section>
      <div className="section-title"><h2>팀원 등록</h2><p>선호 역할과 자신감을 입력하면 자동으로 배정돼요</p></div>
      <div className="stack">{members.map((member, index) => <MemberCard key={member.key} id={`member-${member.key}`} index={index} value={member} open={open === member.key} onToggle={() => setOpen(open === member.key ? null : member.key)} onChange={value => setMembers(list => list.map(item => item.key === member.key ? value : item))}>
          {members.length > 1 && <button type="button" className="text-link" onClick={() => setMembers(list => list.filter(item => item.key !== member.key))}>이 팀원 빼기</button>}</MemberCard>)}
        {members.length < 20 && <button type="button" className="add-card" onClick={addMember}>+ 팀원 추가</button>}</div>
    </form>
    <Link className="text-link" to="/projects">내 프로젝트 보기</Link>
  </Screen>;
}
