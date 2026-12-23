import { Link, useLoaderData, useOutletContext } from 'react-router-dom';
import { Robot } from '../components/Robot';
import { Chips } from '../components/ui';
import { memberName } from '../lib/labels';
import { useMe } from '../lib/useMe';
export function TodayPage() {
    const { project, members, tasks, forecast } = useOutletContext();
    const items = useLoaderData();
    const [me, setMe] = useMe(project.id, members);
    const mine = items.filter(item => me === null || item.assigneeId === me);
    const [first, ...others] = mine;
    const waiting = tasks.filter(task => task.status === 'WAITING' && task.assigneeId === me);
    return <div className="narrow">
    {members.length > 0 && <Chips legend="누구의 작업을 볼까요?" hideLegend name="me" options={[[null, '팀 전체'], ...members.map(member => [member.id, member.name])]} value={me} onChange={setMe}/>}
    {first ? <section className="recommend"><p className="recommend-label"><Robot size={24}/>팀장봇 추천</p><h2>{first.title}{first.percent > 0 ? ' 마무리하기' : ' 시작하기'}</h2>
      <p>{first.daysSaved > 0 ? <>지금 할 수 있는 작업 중에서<br/>팀 일정을 가장 많이 앞당겨요.</> : '일정에 여유가 있을 때 미리 해 두면 좋아요.'}</p>
      <p className="pills">{first.share > 0 && <span>기여도 {first.share}%</span>}<span>남은 {first.remainingHours}시간</span>{me === null && <span>{memberName(members, first.assigneeId)}</span>}</p>
      <Link className="button wide" to={`../tasks/${first.id}`}>{first.percent > 0 ? '진행 기록하기' : '시작하기'} ▶</Link></section> :
            <section className="panel empty"><Robot size={64}/><h2>{forecast && forecast.remainingTasks === 0 ? '모든 작업을 끝냈어요!' : '지금 바로 할 작업은 없어요'}</h2><p>{waiting.length ? `앞 작업이 끝나면 '${waiting[0].title}'을(를) 시작할 수 있어요.` : '다른 팀원이 도움이 필요한지 물어보는 건 어때요?'}</p></section>}
    {others.length > 0 && <><div className="section-heading"><h2>이것도 할 수 있어요</h2></div><ul className="tasks">{others.map(item => <li key={item.id}><Link className="panel task" to={`../tasks/${item.id}`}><span className="task-main"><strong>{item.title}</strong><span>{memberName(members, item.assigneeId)} · 남은 {item.remainingHours}시간</span></span>{item.share > 0 && <span className="task-status">기여도 {item.share}%</span>}</Link></li>)}</ul></>}
    {items.length > 0 && <p className="fine">기여도는 지금 시작할 수 있는 작업들의 일정 단축 효과 중 이 작업이 차지하는 비율이에요.</p>}
  </div>;
}
