import { Outlet, useLoaderData } from 'react-router-dom';
export function ProjectLayout() {
    return <Outlet context={useLoaderData()}/>;
}
