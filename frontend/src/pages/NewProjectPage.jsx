import { useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { MemberFields } from '../components/MemberFields';
import { Robot } from '../components/Robot';
import { Chips, ErrorMessage } from '../components/ui';
import { planApi } from '../features/plan/api';
import { errorMessage } from '../lib/http';
import { PROJECT_TYPES } from '../lib/labels';
const newMember = (key) => ({ key, name: '', role: '기획', confidence: 3, dailyHours: 2 });
export function NewProjectPage() {
    const navigate = useNavigate();
    const nextKey = useRef(2);
    const [name, setName] = useState('');
    const [description, setDescription] = useState('');
    const [deadline, setDeadline] = useState('');
    const [type, setType] = useState('CONTEST');
    const [members, setMembers] = useState([newMember(0), newMember(1)]);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');
    const today = new Date();
    const minimum = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
    async function submit(event) {
        event.preventDefault();
        setBusy(true);
        setError('');
        try {
            const project = await planApi.setup({ name: name.trim(), description, deadline, type,
                members: members.map(({ name: memberName, role, confidence, dailyHours }) => ({ name: memberName.trim(), role, confidence, dailyHours })) });
            navigate(`/projects/${project.id}/assignment`);
        }
        catch (caught) {
            setError([errorMessage(caught), ...Object.values(caught.fields || {})].join(' '));
            setBusy(false);
        }
    }
    return <div className="narrow"><Link className="back-link" to="/projects">← 프로젝트 목록</Link>
    <header className="hero"><span className="hero-robot"><Robot size={72}/></span><h1>새 프로젝트를 시작해볼까요?</h1><p>공모전이든 과제든, 팀장봇이 계획부터<br/>위기 대응까지 함께해요.</p></header>
    <form onSubmit={submit}>
      <section className="panel form-panel">
        <label htmlFor="name">프로젝트 제목</label><input id="name" required maxLength={100} value={name} onChange={event => setName(event.target.value)} placeholder="예: 고등학생 AI·SW 공모전 출품작"/>
        <label htmlFor="deadline">마감일</label><input id="deadline" type="date" required min={minimum} value={deadline} onChange={event => setDeadline(event.target.value)}/>
        <Chips legend="유형" name="type" options={Object.entries(PROJECT_TYPES)} value={type} onChange={setType}/>
        <label htmlFor="description">설명 <span>선택</span></label><textarea id="description" maxLength={2000} rows={2} value={description} onChange={event => setDescription(event.target.value)}/>
      </section>
      <div className="section-heading"><div><h2>팀원 등록</h2><p>선호 역할과 자신감을 입력하면 자동으로 배정돼요</p></div></div>
      {members.map((member, index) => <section className="panel form-panel member-card" key={member.key} aria-label={`팀원 ${index + 1}`}>
        <MemberFields id={`member-${member.key}`} value={member} onChange={value => setMembers(list => list.map(item => item.key === member.key ? value : item))}/>
        {members.length > 1 && <button type="button" className="text-button" onClick={() => setMembers(list => list.filter(item => item.key !== member.key))}>팀원 {index + 1} 빼기</button>}
      </section>)}
      {members.length < 20 && <button type="button" className="secondary wide" onClick={() => setMembers(list => [...list, newMember(nextKey.current++)])}>+ 팀원 추가</button>}
      <ErrorMessage>{error}</ErrorMessage>
      <button type="submit" className="wide submit" disabled={busy}>{busy ? '역할을 나누는 중…' : '역할 배정 받기 →'}</button>
    </form>
  </div>;
}
