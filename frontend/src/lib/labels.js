export const PROJECT_TYPES = { CONTEST: '공모전', ASSESSMENT: '수행평가', PRESENTATION: '발표과제', ETC: '기타' };
export const ROLES = ['기획', '조사', '디자인', '개발', '발표'];
export const PRIORITIES = { MUST: '꼭 필요', SHOULD: '필요', COULD: '없어도 됨' };
export const STATUSES = { DONE: '완료', IN_PROGRESS: '진행 중', READY: '시작 가능', WAITING: '대기', EXCLUDED: '제외됨' };
export const LEVELS = {
    SAFE: { label: '안전', emoji: '🟢', message: '지금 속도라면 문제없어요' },
    CAUTION: { label: '주의', emoji: '🟡', message: '조금만 더 밀리면 위험해요' },
    DANGER: { label: '위험', emoji: '🔴', message: '이대로면 마감을 지키기 어려워요' },
};
/** 'YYYY-MM-DD'를 '10월 20일 (화)'로. 시간대에 따라 날짜가 밀리지 않도록 UTC로 고정한다. */
export function formatDate(value, weekday = false) {
    if (!value)
        return '';
    const date = new Date(`${value}T00:00:00Z`);
    const text = `${date.getUTCMonth() + 1}월 ${date.getUTCDate()}일`;
    return weekday ? `${text} (${'일월화수목금토'[date.getUTCDay()]})` : text;
}
/** '2026-10-20'을 '2026. 10. 20 (화)'로. */
export function formatFullDate(value) {
    const [year, month, day] = value.split('-');
    return `${year}. ${Number(month)}. ${Number(day)} (${'일월화수목금토'[new Date(`${value}T00:00:00Z`).getUTCDay()]})`;
}
export const formatDay = (instant) => new Intl.DateTimeFormat('ko-KR', { month: 'long', day: 'numeric', timeZone: 'Asia/Seoul' }).format(new Date(instant));
export const stars = (count) => '★'.repeat(count) + '☆'.repeat(5 - count);
export function formatDateTime(value) {
    return new Intl.DateTimeFormat('ko-KR', { month: 'long', day: 'numeric', hour: 'numeric', minute: '2-digit', timeZone: 'Asia/Seoul' }).format(new Date(value));
}
/** 마감까지 남은 날. availableDays는 오늘과 마감일을 모두 센 값이다. */
export function dDay(availableDays) {
    if (availableDays <= 0)
        return '마감 지남';
    return availableDays === 1 ? 'D-DAY' : `D-${availableDays - 1}`;
}
export const memberName = (members, id) => members.find(member => member.id === id)?.name || '미배정';
