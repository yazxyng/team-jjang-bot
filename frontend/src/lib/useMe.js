import { useState } from 'react';
/** 로그인 계정과 팀원은 아직 연결되어 있지 않아, 고른 팀원을 이 브라우저에만 기억한다. */
export function useMe(projectId, members) {
    const key = `team-jjang:me:${projectId}`;
    const [stored, setStored] = useState(() => {
        try { return Number(localStorage.getItem(key)) || null; }
        catch { return null; }
    });
    function setMe(id) {
        setStored(id);
        try {
            if (id) localStorage.setItem(key, String(id));
            else localStorage.removeItem(key);
        }
        catch { /* 저장이 막힌 브라우저에서는 이번 화면에서만 유지한다. */ }
    }
    return [members.some(member => member.id === stored) ? stored : null, setMe];
}
