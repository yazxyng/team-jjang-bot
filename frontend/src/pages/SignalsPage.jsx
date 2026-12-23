import { Screen } from '../components/Screen';
import { useLoaderData, useOutletContext } from 'react-router-dom';
const SIGNALS = {
    OVERLOAD: { title: '번아웃 신호', messages: ['모두 감당할 수 있는 양을 맡고 있어요.', n => `남은 날에 비해 작업이 빠듯한 팀원이 ${n}명 있어요.`, n => `마감까지 다 하기 어려운 양을 맡은 팀원이 있어요. 빠듯한 팀원까지 ${n}명이에요. 팀과 이야기해보는 건 어때요?`] },
    INACTIVITY: { title: '무임승차 의심', messages: ['특별한 신호는 없어요.', n => `할 수 있는 작업이 있는데 3일 넘게 기록이 없는 팀원이 ${n}명 있어요. 먼저 안부를 물어보세요.`, n => `3일 넘게 기록이 없는 팀원이 ${n}명이고, 5일이 넘은 사람도 있어요. 막힌 일이 있는지 물어보세요.`] },
    ISOLATION: { title: '고립 신호', messages: ['모두 함께 작업하고 있어요.', n => `맡은 작업이 없거나 앞 작업에 막혀 기다리는 팀원이 ${n}명 있어요.`, n => `맡은 작업이 없거나 앞 작업에 막혀 기다리는 팀원이 ${n}명 있어요. 작업을 나눠 보세요.`] },
};
const LEVELS = ['낮음', '보통', '높음'];
function trendLabel(trend) {
    if (trend === null)
        return ['', '첫 측정'];
    return trend > 0 ? ['up', '▲ 증가'] : trend < 0 ? ['down', '▼ 감소'] : ['', '– 변화없음'];
}
export function SignalsPage() {
    const signals = useLoaderData();
    const { members } = useOutletContext();
    if (!members.length)
        return <Screen title="팀 신호" back=".."><p className="empty">팀원을 등록하면 팀 신호를 볼 수 있어요</p></Screen>;
    return <Screen title="팀 신호" back=".."><p className="tip">작업 기록에서 읽은 신호예요. 사람을 평가하기보다 이야기를 시작하는 데 써 주세요.</p>
    <div className="stack">{signals.map(signal => {
            const { title, messages } = SIGNALS[signal.type];
            const message = messages[signal.level];
            const [className, label] = trendLabel(signal.trend);
            return <section className="card signal" key={signal.type}><header><h2>{title}</h2><span className={`trend ${className}`}>{label}</span></header>
        <div className={`meter meter-${signal.level}`}>{LEVELS.map((name, index) => <span key={name} className={index === signal.level ? 'on' : ''} aria-current={index === signal.level || undefined}><i aria-hidden="true"/>{name}</span>)}</div>
        <p>{typeof message === 'function' ? message(signal.members) : message}</p></section>;
        })}</div></Screen>;
}
