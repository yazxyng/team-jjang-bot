import { useState } from 'react';
import { Link, useLoaderData, useNavigate, useParams } from 'react-router-dom';
import { Robot } from '../components/Robot';
import { Screen } from '../components/Screen';
import { ErrorMessage } from '../components/ui';
import { invitesApi } from '../features/auth/api';
import { errorMessage } from '../lib/http';
export function JoinPage() {
    const { projectName } = useLoaderData();
    const { code } = useParams();
    const navigate = useNavigate();
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');
    async function join() {
        setBusy(true);
        setError('');
        try {
            const project = await invitesApi.join(code);
            navigate(`/projects/${project.id}`, { replace: true });
        }
        catch (caught) {
            setError(errorMessage(caught));
            setBusy(false);
        }
    }
    return <Screen title="팀 초대" footer={<><ErrorMessage>{error}</ErrorMessage><button className="wide" disabled={busy} onClick={join}>{busy ? '참여하는 중…' : '참여하기 →'}</button></>}>
    <div className="hero"><span className="hero-robot"><Robot/></span><h2>{projectName}</h2><p>팀에서 함께하자고 초대했어요.<br/>참여하면 일정과 작업을 같이 볼 수 있어요.</p></div>
    <Link className="text-link" to="/projects">내 프로젝트 보기</Link>
  </Screen>;
}
