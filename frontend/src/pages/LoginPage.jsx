import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Robot } from '../components/Robot';
import { Screen } from '../components/Screen';
import { ErrorMessage } from '../components/ui';
import { authApi } from '../features/auth/api';
import { errorMessage } from '../lib/http';
import { safeNext, setToken } from '../lib/session';
export function LoginPage({ signUp = false }) {
    const navigate = useNavigate();
    const [params] = useSearchParams();
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');
    const next = safeNext(params.get('next'));
    const title = signUp ? '회원가입' : '로그인';
    async function submit(event) {
        event.preventDefault();
        setBusy(true);
        setError('');
        try {
            const { token } = await (signUp ? authApi.signUp : authApi.login)({ username: username.trim(), password });
            setToken(token);
            navigate(signUp && next === '/projects' ? '/projects/new' : next, { replace: true });
        }
        catch (caught) {
            setError(Object.values(caught.fields || {}).join(' ') || errorMessage(caught));
            setBusy(false);
        }
    }
    return <Screen title={title} footer={<><ErrorMessage>{error}</ErrorMessage><button form="account" className="wide" disabled={busy}>{busy ? '확인하는 중…' : `${signUp ? '가입하고 시작하기' : '로그인하기'} →`}</button></>}>
    <div className="hero"><span className="hero-robot"><Robot/></span><h2>{signUp ? '처음 오셨군요, 반가워요!' : '다시 만나서 반가워요!'}</h2><p>{signUp ? <>메일 인증 없이 아이디와 비밀번호만<br/>정하면 바로 시작할 수 있어요.</> : <>팀장봇이 오늘 할 일을<br/>준비해 뒀어요.</>}</p></div>
    <form id="account" className="card form-card" onSubmit={submit}>
      <label htmlFor="username">아이디</label><input id="username" required autoComplete="username" autoCapitalize="none" autoCorrect="off" spellCheck={false} maxLength={20} value={username} onChange={event => setUsername(event.target.value)} placeholder={signUp ? '영문, 숫자, 밑줄(_) 4~20자' : '아이디를 입력해 주세요'}/>
      <label htmlFor="password">비밀번호</label><input id="password" type="password" required minLength={signUp ? 8 : undefined} maxLength={64} autoComplete={signUp ? 'new-password' : 'current-password'} value={password} onChange={event => setPassword(event.target.value)} placeholder={signUp ? '8자 이상' : '비밀번호를 입력해 주세요'}/>
    </form>
    {signUp && <p className="fine">메일을 받지 않아서 비밀번호를 잊으면 찾을 수 없어요. 꼭 적어 두세요.</p>}
    <Link className="text-link" replace to={`${signUp ? '/login' : '/signup'}?next=${encodeURIComponent(next)}`}>{signUp ? '이미 계정이 있어요' : '처음이에요, 회원가입하기'}</Link>
  </Screen>;
}
