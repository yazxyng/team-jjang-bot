import { Link, useLoaderData, useNavigate } from 'react-router-dom';
import { Icon } from '../components/Icons';
import { Screen } from '../components/Screen';
import { authApi } from '../features/auth/api';
import { setToken } from '../lib/session';
import { formatDate, PROJECT_TYPES } from '../lib/labels';
export function ProjectsPage() {
    const projects = useLoaderData();
    const navigate = useNavigate();
    async function logout() {
        await authApi.logout().catch(() => { }); // 서버에 닿지 않아도 이 기기에서는 로그아웃한다.
        setToken(null);
        navigate('/login');
    }
    return <Screen title="내 프로젝트" footer={<Link className="button wide" to="/projects/new">새 프로젝트 시작하기 →</Link>}>
    <ul className="stack">{projects.map(project => <li key={project.id}><Link className="card row" to={`/projects/${project.id}`}><span className="row-main"><strong>{project.name}</strong><span>{PROJECT_TYPES[project.type]} · {formatDate(project.deadline, true)} 마감</span></span><Icon name="next" size={20}/></Link></li>)}</ul>
    {projects.length === 0 && <p className="empty">아직 프로젝트가 없어요.</p>}
    <button className="text-link" onClick={logout}>로그아웃</button>
  </Screen>;
}
