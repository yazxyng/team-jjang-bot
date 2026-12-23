import { Link, useLoaderData } from 'react-router-dom';
import { Robot } from '../components/Robot';
import { formatDate, PROJECT_TYPES } from '../lib/labels';
export function ProjectsPage() {
    const projects = useLoaderData();
    return <>
    <section className="page-heading"><div><h1>우리 팀의 프로젝트</h1><p>위기가 시작되는 순간, 팀장봇이 먼저 알려드려요.</p></div>{projects.length > 0 && <Link className="button" to="/projects/new">+ 새 프로젝트</Link>}</section>
    {projects.length === 0 ? <section className="panel empty"><Robot size={72}/><h2>첫 프로젝트를 시작해 보세요</h2><p>마감일과 팀원만 알려주면 역할과 일정을 나눠드려요.</p><Link className="button" to="/projects/new">프로젝트 만들기</Link></section> :
            <div className="project-grid">{projects.map(project => <Link className="panel project-card" key={project.id} to={`/projects/${project.id}`}>
        <span className="tag">{PROJECT_TYPES[project.type]}</span><h2>{project.name}</h2><p>{project.description}</p><span className="card-footer"><time dateTime={project.deadline}>{formatDate(project.deadline, true)} 마감</time></span>
      </Link>)}</div>}
  </>;
}
