import { Link, useLoaderData, useOutletContext } from 'react-router-dom';
import { Icon } from '../components/Icons';
import { Robot, RobotFace } from '../components/Robot';
import { Screen } from '../components/Screen';
import { Chips } from '../components/ui';
import { memberName } from '../lib/labels';
import { useMe } from '../lib/useMe';
export function TodayPage() {
    const { project, members, tasks, forecast } = useOutletContext();
    const items = useLoaderData();
    const [me, setMe] = useMe(project.id, members);
    const [first, ...others] = items.filter(item => me === null || item.assigneeId === me);
    const waiting = tasks.find(task => task.status === 'WAITING' && task.assigneeId === me);
    return <Screen title="오늘의 작업">
    {first ? <section className="recommend"><p className="recommend-label"><RobotFace/>팀장봇 추천</p><h2>{first.title}<br/>{first.percent > 0 ? '마무리하기' : '시작하기'}</h2>
      <p>{first.daysSaved > 0 ? <>이 작업을 끝내면 {me === null ? '팀 전체 위험이' : '내 작업 중에서 위험이'}<br/>가장 많이 줄어요.</> : <>일정에 여유가 있을 때<br/>미리 해 두면 좋아요.</>}</p>
      {first.share > 0 && <span className="share">기여도 {first.share}%</span>}
      <Link className="button wide" to={`../tasks/${first.id}`}>{first.percent > 0 ? '이어서 하기' : '시작하기'} ▶</Link></section> :
            <section className="empty"><Robot/><h2>{forecast && forecast.remainingTasks === 0 ? '모든 작업을 끝냈어요!' : '지금 바로 할 작업은 없어요'}</h2><p>{waiting ? `'${waiting.title}'은 앞 작업이 끝나면 시작할 수 있어요.` : '도움이 필요한 팀원이 있는지 물어보는 건 어때요?'}</p></section>}
    {members.length > 0 && <><div className="section-title"><h2>누구의 작업을 볼까요?</h2></div><Chips legend="누구의 작업을 볼까요?" hideLegend name="me" options={[[null, '팀 전체'], ...members.map(member => [member.id, member.name])]} value={me} onChange={setMe}/></>}
    {others.length > 0 && <><div className="section-title"><h2>이것도 할 수 있어요</h2></div><ul className="stack">{others.map(item => <li key={item.id}><Link className="card row" to={`../tasks/${item.id}`}><span className="row-main"><strong>{item.title}</strong><span>{memberName(members, item.assigneeId)}{item.share > 0 && ` · 기여도 ${item.share}%`}</span></span><Icon name="next" size={20}/></Link></li>)}</ul></>}
    <Link className="text-link" to="..">일정으로 돌아가기</Link>
  </Screen>;
}
