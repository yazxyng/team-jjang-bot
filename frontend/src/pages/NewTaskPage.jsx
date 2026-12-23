import { useState } from 'react';
import { useNavigate, useOutletContext } from 'react-router-dom';
import { Chips, ErrorMessage, HoursFields } from '../components/ui';
import { tasksApi } from '../features/tasks/api';
import { PRIORITIES, ROLES } from '../lib/labels';
import { useMutation } from '../lib/useMutation';
export function NewTaskPage() {
    const { project, members } = useOutletContext();
    const navigate = useNavigate();
    const { run, busy, error } = useMutation();
    const [form, setForm] = useState({ title: '', category: '기획', priority: 'MUST', assigneeId: '', optimisticHours: 2, likelyHours: 4, pessimisticHours: 8 });
    const set = (field) => (event) => setForm({ ...form, [field]: event.target.value });
    async function submit(event) {
        event.preventDefault();
        const input = { ...form, title: form.title.trim(), assigneeId: form.assigneeId ? Number(form.assigneeId) : null };
        if (await run(() => tasksApi.create(project.id, input)))
            navigate(`/projects/${project.id}`);
    }
    return <form className="narrow" onSubmit={submit}><div className="section-heading"><h2>작업 추가</h2></div><ErrorMessage>{error}</ErrorMessage><section className="panel form-panel">
    <label htmlFor="title">작업 이름</label><input id="title" required maxLength={200} value={form.title} onChange={set('title')} placeholder="예: 설문조사 정리"/>
    <Chips legend="분야" name="category" options={ROLES.map(role => [role, role])} value={form.category} onChange={category => setForm({ ...form, category })}/>
    <Chips legend="중요도" name="priority" options={Object.entries(PRIORITIES)} value={form.priority} onChange={priority => setForm({ ...form, priority })}/>
    <label htmlFor="new-assignee">담당자</label><select id="new-assignee" value={form.assigneeId} onChange={set('assigneeId')}><option value="">나중에 정하기</option>{members.map(member => <option key={member.id} value={member.id}>{member.name}</option>)}</select>
    <HoursFields value={form} onChange={setForm}/>
    <button className="wide" disabled={busy}>{busy ? '추가하는 중…' : '추가하기'}</button></section></form>;
}
