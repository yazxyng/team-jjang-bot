const KEY = 'team-jjang:token';
let memory = null;
/** 로그인 토큰. 저장이 막힌 브라우저에서는 새로고침 전까지만 유지한다. */
export function getToken() {
    try { return localStorage.getItem(KEY) || memory; }
    catch { return memory; }
}
export function setToken(token) {
    memory = token;
    try {
        if (token) localStorage.setItem(KEY, token);
        else localStorage.removeItem(KEY);
    }
    catch { /* memory에만 남긴다. */ }
}
export const loginPath = (next) => `/login?next=${encodeURIComponent(next)}`;
/** 로그인 뒤 다른 사이트로 보내는 링크가 되지 않도록 이 앱 안의 주소만 받는다. */
export const safeNext = (next) => (/^\/(?![/\\])/.test(next || '') ? next : '/projects');
