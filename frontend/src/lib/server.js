/** 배포한 무료 서버는 15분 동안 요청이 없으면 꺼진다. 요청을 보내기 전에 켜졌는지 확인하고, 오래 걸리면 화면에 알린다. */
export const baseUrl = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/+$/, '');
const sleeps = !/^https?:\/\/(localhost|127\.0\.0\.1)(:|$)/.test(baseUrl);
const IDLE = 10 * 60_000, NOTICE_AFTER = 2_000, GIVE_UP_AFTER = 4 * 60_000, TRY_LIMIT = 60_000, RETRY_DELAY = 3_000;
let lastAnswer = -Infinity;
let waking = null;
let status = 'ready'; // ready | waking | failed
const listeners = new Set();
export const getServerStatus = () => status;
export function subscribeServer(listener) {
    listeners.add(listener);
    return () => listeners.delete(listener);
}
function setStatus(next) {
    status = next;
    listeners.forEach(listener => listener());
}
export function serverAnswered() {
    lastAnswer = Date.now();
}
/** 로그인하지 않은 요청이라 켜져 있으면 401이 온다. 켜지는 중에는 연결 오류나 502~504가 온다. */
async function isAwake() {
    try {
        const response = await fetch(`${baseUrl}/api/projects`, { cache: 'no-store', signal: AbortSignal.timeout(TRY_LIMIT) });
        return ![502, 503, 504].includes(response.status);
    }
    catch {
        return false;
    }
}
async function wake() {
    const startedAt = Date.now();
    const notice = setTimeout(() => setStatus('waking'), NOTICE_AFTER);
    try {
        while (!await isAwake()) {
            if (globalThis.navigator?.onLine === false)
                return; // 인터넷이 끊긴 경우는 원래 요청의 연결 오류로 안내한다.
            if (Date.now() - startedAt > GIVE_UP_AFTER) {
                setStatus('failed');
                return;
            }
            await new Promise(resolve => setTimeout(resolve, RETRY_DELAY));
        }
        serverAnswered();
    }
    finally {
        clearTimeout(notice);
        waking = null;
        if (status === 'waking')
            setStatus('ready');
    }
}
/** 서버가 켜질 때까지 기다린다. 최근에 응답을 받았으면 바로 끝난다. */
export function waitForServer() {
    if (!sleeps || Date.now() - lastAnswer < IDLE)
        return Promise.resolve();
    return waking ??= wake();
}
