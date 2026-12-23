import { useState } from 'react';
import { Link, useOutletContext } from 'react-router-dom';
import { ForecastCard } from '../components/ForecastCard';
import { Icon } from '../components/Icons';
import { Robot } from '../components/Robot';
import { Screen } from '../components/Screen';
import { Ring } from '../components/ui';
import { formatDate, memberName, STATUSES } from '../lib/labels';
import { useMe } from '../lib/useMe';
const MORE = [['today', '오늘 뭐 해야 돼?', '팀장봇이 지금 할 일을 골라줘요'], ['signals', '팀 신호', '번아웃·무임승차·고립을 살펴봐요'], ['assignment', '역할배정 결과', '맡은 작업을 확인하고 팀원을 초대해요']];
export function SchedulePage() {
    const { project, members, tasks, forecast } = useOutletContext();
    const [me, setMe] = useMe(project.id, members);
    const [mineOnly, setMineOnly] = useState(false);
    if (!forecast)
        return <Screen title="일정" back="/projects" footer={<Link className="button wide" to="assignment">계획 시작하기 →</Link>}><section className="empty"><Robot/><h2>아직 진행할 작업이 없어요</h2><p>팀원을 등록하면 기본 계획을 만들어 드려요.</p><Link className="text-link" to="tasks/new">작업 직접 추가</Link></section></Screen>;
    const filtering = mineOnly && me;
    const shown = tasks.filter(task => !filtering || task.assigneeId === me);
    const atRisk = forecast.level !== 'SAFE' && forecast.remainingTasks > 0;
    return <Screen title="일정" back="/projects" action={<Link className="bell" to="history" aria-label={atRisk ? 'Risk History, 위험 알림 있음' : 'Risk History'}><Icon name="bell"/>{atRisk && <i/>}</Link>}
      footer={atRisk && <Link className="button wide" to="rescue">해결 방법 보기 →</Link>}>
    <ForecastCard probability={forecast.probability} level={forecast.level} done={forecast.remainingTasks === 0} after={<Ring value={forecast.probability} level={forecast.level}/>}/>
    <div className="section-title with-filters"><h2>작업 목록</h2><div>
      <button className={filtering ? 'pill' : 'pill on'} aria-pressed={!filtering} onClick={() => setMineOnly(false)}>전체</button>
      <button className={filtering ? 'pill on' : 'pill'} aria-pressed={!!filtering} disabled={!members.length} onClick={() => { setMineOnly(true); if (!me) setMe(members[0].id); }}>내 작업</button></div></div>
    {filtering && <p className="me"><label htmlFor="me">나는</label><select id="me" value={me} onChange={event => setMe(Number(event.target.value))}>{members.map(member => <option key={member.id} value={member.id}>{member.name}</option>)}</select></p>}
    <ul className="stack">{shown.map(task => <li key={task.id}><Link className={`card row task-${task.status.toLowerCase()}`} to={`tasks/${task.id}`}><span className="task-check" aria-hidden="true">{task.status === 'DONE' && <Icon name="check" size={16}/>}</span>
      <span className="row-main"><strong>{task.title}</strong><span>{memberName(members, task.assigneeId)}{task.startDate && ` · ${formatDate(task.startDate)}${task.endDate !== task.startDate ? ` ~ ${formatDate(task.endDate)}` : ''}`}</span></span><span className="task-status">{task.status === 'IN_PROGRESS' ? `${task.percent}%` : STATUSES[task.status]}</span></Link></li>)}
      {shown.length === 0 && <li className="empty">맡은 작업이 없어요</li>}
      <li><Link className="add-card" to="tasks/new">+ 작업 추가</Link></li></ul>
    <div className="section-title"><h2>더 보기</h2></div>
    <ul className="stack">{MORE.map(([to, title, text]) => <li key={to}><Link className="card row" to={to}><span className="row-main"><strong>{title}</strong><span>{text}</span></span><Icon name="next" size={20}/></Link></li>)}</ul>
  </Screen>;
}
