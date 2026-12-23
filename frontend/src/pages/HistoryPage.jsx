import { useLoaderData } from 'react-router-dom';
import { Screen } from '../components/Screen';
import { formatDay } from '../lib/labels';
export function HistoryPage() {
    const items = [...useLoaderData()].reverse();
    return <Screen title="Risk History" back="..">
    <ol className="stack">{items.map(item => <li className="card row" key={item.id}><i className={`dot dot-${item.level.toLowerCase()}`} aria-hidden="true"/><div className="row-main"><strong>{item.probability}% {item.change > 0 && '↑ '}{item.change < 0 && '↓ '}{item.reason}</strong><time dateTime={item.recordedAt}>{formatDay(item.recordedAt)}</time></div></li>)}</ol>
    {items.length === 0 ? <p className="empty">아직 기록이 없어요</p> : <p className="fine">확률은 예상 시간으로 5,000번 모의 계산한 추정치예요.</p>}
  </Screen>;
}
