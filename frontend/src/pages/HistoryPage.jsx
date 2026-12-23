import { useLoaderData } from 'react-router-dom';
import { formatDateTime } from '../lib/labels';
export function HistoryPage() {
    const items = useLoaderData();
    return <div className="narrow"><div className="section-heading"><div><h2>Risk History</h2><p>확률이 언제, 왜 바뀌었는지 볼 수 있어요</p></div></div>
    {items.length ? <ol className="history">{items.map(item => <li className="panel" key={item.id}><i className={`dot dot-${item.level.toLowerCase()}`} aria-hidden="true"/><div><strong>{item.probability}% {item.change > 0 && <span className="up">↑ {item.change}</span>}{item.change < 0 && <span className="down">↓ {-item.change}</span>}</strong><p>{item.reason}</p><time dateTime={item.recordedAt}>{formatDateTime(item.recordedAt)}</time></div></li>)}</ol> : <p className="panel empty muted">아직 기록이 없어요.</p>}</div>;
}
