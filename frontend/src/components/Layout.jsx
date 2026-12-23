import { Link, NavLink, Outlet, useNavigation } from 'react-router-dom';
import { Robot } from './Robot';
export function Layout() {
    const navigation = useNavigation();
    return <>
    <a className="skip-link" href="#main">본문으로 이동</a>
    <header className="header"><div className="header-inner">
      <Link to="/projects" className="brand"><Robot size={32}/>팀장봇</Link>
      <nav aria-label="주 메뉴"><NavLink to="/projects">프로젝트</NavLink></nav>
    </div></header>
    {navigation.state !== 'idle' && <div className="loading-bar" role="status"><span className="sr-only">불러오는 중…</span></div>}
    <main id="main" className="container" aria-busy={navigation.state !== 'idle'}><Outlet /></main>
  </>;
}
