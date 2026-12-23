import { LEVELS } from '../lib/labels';
import { LevelBadge } from './ui';
/** 일정과 RESCUE 화면 위쪽의 확률 카드. 숫자 옆 내용만 화면마다 다르다. */
export function ForecastCard({ probability, level, done, before, after }) {
    return <section className={`forecast forecast-${level.toLowerCase()}`}><h2>마감 준수 확률</h2>
    <div className="forecast-value">{before}<strong>{probability}%</strong>{after}</div>
    <p className="forecast-message"><LevelBadge level={level}/>{done ? '모든 작업을 끝냈어요' : LEVELS[level].message}</p></section>;
}
