import { useState } from 'react';
import { Link, useLoaderData, useNavigate, useOutletContext, useParams } from 'react-router-dom';
import { Screen } from '../components/Screen';
import { ErrorMessage, HoursFields } from '../components/ui';
import { progressApi } from '../features/progress/api';
import { tasksApi } from '../features/tasks/api';
import { formatDateTime, PRIORITIES, STATUSES } from '../lib/labels';
import { useMutation } from '../lib/useMutation';
export function TaskPage() {
    const { project, members, tasks } = useOutletContext();
    const { taskId } = useParams();
    const task = tasks.find(item => item.id === Number(taskId));
    if (!task)
        return <Screen title="진행 업데이트" back=".."><section className="empty"><h2>작업을 찾을 수 없어요</h2><Link className="text-link" to="..">일정으로 돌아가기</Link></section></Screen>;
    return <TaskDetail key={task.id} project={project} members={members} tasks={tasks} task={task}/>;
}
function TaskDetail({ project, members, tasks, task }) {
    const { history, dependencies } = useLoaderData();
    const navigate = useNavigate();
    const { run, busy, error } = useMutation();
    const [percent, setPercent] = useState(task.percent);
    const [remaining, setRemaining] = useState('');
    const [note, setNote] = useState('');
    const [predecessor, setPredecessor] = useState('');
    const [overlap, setOverlap] = useState(false);
    const [info, setInfo] = useState({ title: task.title, optimisticHours: task.optimisticHours, likelyHours: task.likelyHours, pessimisticHours: task.pessimisticHours });
    const excluded = task.status === 'EXCLUDED';
    const linked = new Set(dependencies.map(item => item.predecessorTaskId));
    const choices = tasks.filter(item => item.id !== task.id && !linked.has(item.id));
    async function save(event) {
        event.preventDefault();
        const saved = await run(() => progressApi.create(project.id, task.id, { percent, note: note.trim(), remainingHours: percent < 100 && remaining ? Number(remaining) : null }));
        if (saved)
            navigate(`/projects/${project.id}`);
    }
    async function link(event) {
        event.preventDefault();
        if (await run(() => tasksApi.addDependency(project.id, task.id, { predecessorTaskId: Number(predecessor), overlapAllowed: overlap }))) {
            setPredecessor('');
            setOverlap(false);
        }
    }
    async function remove() {
        if (window.confirm(`'${task.title}' 작업을 삭제할까요?`)) {
            const removed = await run(() => tasksApi.remove(project.id, task.id));
            if (removed)
                navigate(`/projects/${project.id}`);
        }
    }
    return <Screen title="진행 업데이트" back=".." footer={<><ErrorMessage>{error}</ErrorMessage>{excluded ? <button className="wide" disabled={busy} onClick={() => run(() => tasksApi.changeExcluded(project.id, task.id, false))}>계획에 다시 포함하기 →</button> : <button form="progress" className="wide" disabled={busy}>{busy ? '확률을 다시 계산하는 중…' : '기록하기 →'}</button>}</>}>
    <div className="section-title"><h2>{task.title}</h2><p>{STATUSES[task.status]} · {PRIORITIES[task.priority]} · 예상 {task.optimisticHours}~{task.pessimisticHours}시간</p></div>
    <div className="stack">
    {!excluded &&
            <form id="progress" className="card form-card" onSubmit={save}>
        <label htmlFor="percent" className="percent-label">얼마나 했나요? <output>{percent}%</output></label>
        <input id="percent" type="range" style={{ '--value': `${percent}%` }} min="0" max="100" step="5" value={percent} onChange={event => setPercent(Number(event.target.value))}/>
        {percent < 100 && <><label htmlFor="remaining">앞으로 몇 시간 더 걸릴까요? <span>비우면 진행률로 계산해요</span></label><input id="remaining" type="number" inputMode="numeric" min="1" max="100000" value={remaining} onChange={event => setRemaining(event.target.value)} placeholder={`예: ${Math.max(1, Math.round(task.likelyHours * (100 - percent) / 100))}`}/></>}
        <label htmlFor="note">메모 <span>선택</span></label><textarea id="note" rows={2} maxLength={1000} value={note} onChange={event => setNote(event.target.value)} placeholder="막힌 점이 있으면 남겨 주세요"/>
      </form>}
    <section className="card form-card"><h2>담당자</h2><label className="sr-only" htmlFor="assignee">담당자</label>
      <select id="assignee" value={task.assigneeId ?? ''} disabled={busy} onChange={event => run(() => tasksApi.changeAssignee(project.id, task.id, event.target.value ? Number(event.target.value) : null))}><option value="">미배정</option>{members.map(member => <option key={member.id} value={member.id}>{member.name} · {member.role}</option>)}</select></section>
    <section className="card form-card"><h2>먼저 끝나야 하는 작업</h2>
      {dependencies.length ? <ul className="links">{dependencies.map(item => <li key={item.id}><span>{item.predecessorTitle}{item.overlapAllowed && <span className="tag">동시 진행 가능</span>}</span><button className="text-link" disabled={busy} onClick={() => run(() => tasksApi.removeDependency(project.id, task.id, item.predecessorTaskId))}>연결 해제<span className="sr-only"> {item.predecessorTitle}</span></button></li>)}</ul> : <p className="muted">바로 시작할 수 있는 작업이에요.</p>}
      {choices.length > 0 && <form className="link-form" onSubmit={link}><label className="sr-only" htmlFor="predecessor">선행 작업 추가</label><select id="predecessor" required value={predecessor} onChange={event => setPredecessor(event.target.value)}><option value="">작업 선택</option>{choices.map(item => <option key={item.id} value={item.id}>{item.title}</option>)}</select><button className="secondary" disabled={busy}>연결</button>
        <label className="check"><input type="checkbox" checked={overlap} onChange={event => setOverlap(event.target.checked)}/>급하면 동시에 진행해도 돼요</label></form>}
    </section>
    <details className="card form-card"><summary>작업 이름·예상 시간 수정</summary><form onSubmit={event => { event.preventDefault(); run(() => tasksApi.update(project.id, task.id, { ...info, title: info.title.trim() })); }}>
      <label htmlFor="title">작업 이름</label><input id="title" required maxLength={200} value={info.title} onChange={event => setInfo({ ...info, title: event.target.value })}/><HoursFields value={info} onChange={setInfo}/><button className="secondary" disabled={busy}>저장하기</button></form></details>
    <section className="card form-card"><h2>지난 기록</h2>{history.length ? <ol className="log">{history.map(item => <li key={item.id}><strong>{item.percent}%</strong><div>{item.note && <p>{item.note}</p>}<time dateTime={item.recordedAt}>{formatDateTime(item.recordedAt)}{item.remainingHours && ` · 남은 ${item.remainingHours}시간`}</time></div></li>)}</ol> : <p className="muted">아직 기록이 없어요.</p>}</section>
    </div>
    <div className="text-actions">{!excluded && <button className="text-link" disabled={busy} onClick={() => run(() => tasksApi.changeExcluded(project.id, task.id, true))}>계획에서 제외</button>}{history.length === 0 && <button className="text-link danger" disabled={busy} onClick={remove}>작업 삭제</button>}</div>
  </Screen>;
}
