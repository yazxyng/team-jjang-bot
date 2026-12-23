import { Link, useLoaderData } from 'react-router-dom';
import { Icon } from '../components/Icons';
import { Screen } from '../components/Screen';
import { formatDate, PROJECT_TYPES } from '../lib/labels';
export function ProjectsPage() {
    const projects = useLoaderData();
    return <Screen title="내 프로젝트" footer={<Link className="button wide" to="/projects/new">새 프로젝트 시작하기 →</Link>}>
    <ul className="stack">{projects.map(project => <li key={project.id}><Link className="card row" to={`/projects/${project.id}`}><span className="row-main"><strong>{project.name}</strong><span>{PROJECT_TYPES[project.type]} · {formatDate(project.deadline, true)} 마감</span></span><Icon name="next" size={20}/></Link></li>)}</ul>
    {projects.length === 0 && <p className="empty">아직 프로젝트가 없어요.</p>}
  </Screen>;
}
