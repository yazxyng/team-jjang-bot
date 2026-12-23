import { Outlet, useNavigation } from 'react-router-dom';
export function Layout() {
    const navigation = useNavigation();
    return <>{navigation.state !== 'idle' && <div className="loading-bar" role="status"><span className="sr-only">불러오는 중…</span></div>}<Outlet /></>;
}
