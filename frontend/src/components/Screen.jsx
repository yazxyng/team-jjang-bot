import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Icon } from './Icons';
/** 시안의 화면 틀: 가운데 제목, 필요할 때만 뒤로 가기와 오른쪽 버튼, 아래에 붙는 큰 버튼. */
export function Screen({ title, back, action, footer, children }) {
    useEffect(() => { document.title = `${title} | 팀장봇`; }, [title]);
    return <div className="screen">
    <header className="topbar">{back && <Link className="topbar-back" to={back} aria-label="뒤로"><Icon name="back"/></Link>}<h1>{title}</h1>{action && <div className="topbar-action">{action}</div>}</header>
    <main>{children}</main>
    {footer && <div className="bottom-action">{footer}</div>}
  </div>;
}
