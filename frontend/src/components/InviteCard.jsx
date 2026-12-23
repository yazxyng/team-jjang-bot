import { useState } from 'react';
import { invitesApi } from '../features/auth/api';
import { errorMessage } from '../lib/http';
import { ErrorMessage } from './ui';
/** 링크를 먼저 받아 두고 복사는 따로 누르게 한다. Safari는 요청을 기다린 뒤의 복사를 막는다. */
export function InviteCard({ projectId }) {
    const [link, setLink] = useState('');
    const [message, setMessage] = useState('');
    const [error, setError] = useState('');
    async function open() {
        setError('');
        try { setLink(`${location.origin}/join/${(await invitesApi.code(projectId)).code}`); }
        catch (caught) { setError(errorMessage(caught)); }
    }
    async function copy() {
        try {
            await navigator.clipboard.writeText(link);
            setMessage('복사했어요. 팀원에게 보내 주세요.');
        }
        catch { setMessage('링크를 길게 눌러 직접 복사해 주세요.'); }
    }
    return <section className="card form-card invite"><h2>팀원 초대</h2><ErrorMessage>{error}</ErrorMessage>
    {link ? <><div className="link-form"><input aria-label="초대 링크" readOnly value={link} onFocus={event => event.target.select()}/><button className="secondary" onClick={copy}>복사</button></div><p className="muted" role="status">{message || '링크를 받은 사람은 누구나 이 프로젝트에 들어올 수 있어요.'}</p></> :
            <button className="secondary wide" onClick={open}>초대 링크 만들기</button>}</section>;
}
