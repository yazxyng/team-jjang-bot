import { useState } from 'react';
import { Link, useLoaderData, useNavigate, useOutletContext } from 'react-router-dom';
import { ErrorMessage, LevelBadge } from '../components/ui';
import { riskApi } from '../features/risk/api';
import { LEVELS } from '../lib/labels';
import { useMutation } from '../lib/useMutation';
const ICONS = { EXCLUDE: '⊖', REASSIGN: '⇄', PARALLEL: '=' };
export function RescuePage() {
    const { project, forecast } = useOutletContext();
    const rescue = useLoaderData();
    const navigate = useNavigate();
    const { run, busy, error } = useMutation();
    const [picked, setPicked] = useState(null);
    if (!rescue)
        return <section className="panel empty"><h2>아직 계산할 계획이 없어요</h2><Link className="button" to="../assignment">계획 시작하기</Link></section>;
    const { probability, previousProbability, level, options } = rescue;
    const selected = options.find(option => option.id === picked) || options[0];
    const dropped = previousProbability !== null && previousProbability > probability;
    const done = forecast?.remainingTasks === 0;
    async function apply() {
        if (await run(() => riskApi.apply(project.id, selected.id)))
            navigate(`/projects/${project.id}/history`);
    }
    return <div className="narrow rescue">
    <section className={`rescue-card rescue-${level.toLowerCase()}`}><h2>마감 준수 확률</h2><p className="rescue-value">{dropped && <><s><span className="sr-only">이전 </span>{previousProbability}%</s><span aria-hidden="true">→</span></>}<strong>{probability}%</strong></p><p className="forecast-message"><LevelBadge level={level}/>{done ? '모든 작업을 끝냈어요' : LEVELS[level].message}</p></section>
    <ErrorMessage>{error}</ErrorMessage>
    {selected ? <><div className="section-heading"><div><h2>팀장봇이 {options.length}가지 방법을 찾았어요</h2><p>하나를 선택하면 바로 일정에 적용돼요</p></div></div>
      <fieldset className="options"><legend className="sr-only">계획을 바꾸는 방법</legend>{options.map(option => <label key={option.id} className={option.id === selected.id ? 'option on' : 'option'}>
        <span className="option-icon" aria-hidden="true">{ICONS[option.type]}</span><span className="option-main"><strong>{option.title}</strong><span>{option.description}{option.daysSaved >= 0.5 && ` · 약 ${option.daysSaved}일 단축`}</span></span>
        <span className="option-value">{option.probability}%{option.gain > 0 && ' ↑'}</span><input type="radio" name="option" checked={option.id === selected.id} onChange={() => setPicked(option.id)}/></label>)}</fieldset>
      <button className="wide submit" disabled={busy} onClick={apply}>{busy ? '계획을 다시 세우는 중…' : '이 방법 적용하기 →'}</button></> :
            !done && <section className="panel empty"><h2>{level === 'SAFE' ? '지금 계획이 가장 좋아요' : '계획만 바꿔서는 나아지지 않아요'}</h2><p>{level === 'SAFE' ? '바꿀 필요 없이 이대로 진행하면 돼요.' : '하루 작업 시간을 늘리거나, 덜 중요한 작업을 줄이는 걸 팀과 이야기해 보세요.'}</p></section>}
  </div>;
}
