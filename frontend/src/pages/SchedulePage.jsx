import { useState } from 'react';
import { Link, useOutletContext } from 'react-router-dom';
import { LevelBadge, Ring } from '../components/ui';
import { formatDate, LEVELS, memberName, STATUSES } from '../lib/labels';
import { useMe } from '../lib/useMe';
function ForecastCard({ forecast, deadline }) {
    const done = forecast.remainingTasks === 0;
    return <section className={`forecast forecast-${forecast.level.toLowerCase()}`}>
    <h2>마감 준수 확률</h2>
    <div className="forecast-value"><strong>{forecast.probability}%</strong><Ring value={forecast.probability} level={forecast.level}/></div>
    <p className="forecast-message"><LevelBadge level={forecast.level}/>{done ? '모든 작업을 끝냈어요' : LEVELS[forecast.level].message}</p>
    {!done && <dl><div><dt>예상 완료</dt><dd>{formatDate(forecast.expectedFinish)}</dd></div><div><dt>늦어지면</dt><dd>{formatDate(forecast.cautiousFinish)}</dd></div><div><dt>마감</dt><dd>{formatDate(deadline)}</dd></div></dl>}
    {!done && <p className="fine">예상 시간으로 {forecast.iterations.toLocaleString()}번 모의 계산한 추정치예요.</p>}
    {forecast.level !== 'SAFE' && !done && <Link className="button wide" to="rescue">{forecast.previousProbability > forecast.probability ? `${forecast.previousProbability}%에서 떨어졌어요 · ` : ''}해결 방법 보기 →</Link>}
  </section>;
}
export function SchedulePage() {
    const { project, members, tasks, forecast } = useOutletContext();
    const [me, setMe] = useMe(project.id, members);
    const [mineOnly, setMineOnly] = useState(false);
    if (!forecast)
        return <section className="panel empty"><h2>아직 진행할 작업이 없어요</h2><p>팀원을 등록하면 기본 계획을 만들어 드려요.</p><div className="actions"><Link className="button" to="assignment">계획 시작하기</Link><Link className="button secondary" to="tasks/new">작업 직접 추가</Link></div></section>;
    const filtering = mineOnly && me;
    const shown = tasks.filter(task => !filtering || task.assigneeId === me);
    return <div className="schedule">
    <div><ForecastCard forecast={forecast} deadline={project.deadline}/>
      {forecast.unassignedTasks > 0 && <p className="notice panel">담당자가 없는 작업이 {forecast.unassignedTasks}개 있어요. <Link to="assignment">배정하기</Link></p>}</div>
    <section><div className="section-heading"><h2>작업 목록</h2><div className="filters">
        <button className={filtering ? 'chip-button' : 'chip-button on'} aria-pressed={!filtering} onClick={() => setMineOnly(false)}>전체</button>
        <button className={filtering ? 'chip-button on' : 'chip-button'} aria-pressed={!!filtering} onClick={() => { setMineOnly(true); if (!me && members.length) setMe(members[0].id); }} disabled={!members.length}>내 작업</button></div></div>
      {filtering && <p className="me"><label htmlFor="me">나는</label><select id="me" value={me} onChange={event => setMe(Number(event.target.value))}>{members.map(member => <option key={member.id} value={member.id}>{member.name}</option>)}</select></p>}
      <ul className="tasks">{shown.map(task => <li key={task.id}><Link className={`panel task task-${task.status.toLowerCase()}`} to={`tasks/${task.id}`}>
        <span className="task-check" aria-hidden="true">{task.status === 'DONE' ? '✓' : ''}</span>
        <span className="task-main"><strong>{task.title}</strong><span>{memberName(members, task.assigneeId)}{task.startDate && ` · ${formatDate(task.startDate)}${task.endDate !== task.startDate ? ` ~ ${formatDate(task.endDate)}` : ''}`}</span>
          {task.percent > 0 && task.percent < 100 && <span className="bar"><i style={{ width: `${task.percent}%` }}/></span>}</span>
        <span className="task-status">{task.status === 'IN_PROGRESS' ? `${task.percent}%` : STATUSES[task.status]}</span></Link></li>)}</ul>
      {shown.length === 0 && <p className="panel empty muted">맡은 작업이 없어요.</p>}
      <div className="actions"><Link className="button secondary" to="tasks/new">+ 작업 추가</Link><Link className="button secondary" to="assignment">역할 배정 보기</Link></div>
    </section>
  </div>;
}
