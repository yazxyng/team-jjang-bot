import { Link, NavLink, Outlet, useLoaderData } from 'react-router-dom';
import { dDay, formatDate, PROJECT_TYPES } from '../lib/labels';
const TABS = [['', '일정'], ['today', '오늘'], ['rescue', 'RESCUE'], ['history', '기록'], ['signals', '팀 신호']];
export function ProjectLayout() {
    const overview = useLoaderData();
    const { project, forecast } = overview;
    return <>
    <Link className="back-link" to="/projects">← 프로젝트 목록</Link>
    <section className="project-heading"><div><p className="eyebrow">{PROJECT_TYPES[project.type]}</p><h1>{project.name}</h1>{project.description && <p>{project.description}</p>}</div>
      <p className="deadline">{forecast && <strong>{dDay(forecast.availableDays)}</strong>}<time dateTime={project.deadline}>{formatDate(project.deadline, true)} 마감</time></p></section>
    <nav className="tabs" aria-label="프로젝트 메뉴">{TABS.map(([path, label]) => <NavLink key={path} to={path} end={path === ''}>{label}
      {path === 'rescue' && forecast?.level === 'DANGER' && <i className="alert-dot"><span className="sr-only"> 위험</span></i>}</NavLink>)}</nav>
    <Outlet context={overview}/>
  </>;
}
