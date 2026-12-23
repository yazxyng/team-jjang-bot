import { createBrowserRouter, redirect } from 'react-router-dom';
import { Layout } from '../components/Layout';
import { ProjectLayout } from '../components/ProjectLayout';
import { RouteError } from '../components/RouteError';
import { invitesApi } from '../features/auth/api';
import { planApi } from '../features/plan/api';
import { progressApi } from '../features/progress/api';
import { projectsApi } from '../features/projects/api';
import { riskApi } from '../features/risk/api';
import { tasksApi } from '../features/tasks/api';
import { ApiError } from '../lib/http';
import { getToken, loginPath } from '../lib/session';
import { AssignmentPage } from '../pages/AssignmentPage';
import { HistoryPage } from '../pages/HistoryPage';
import { JoinPage } from '../pages/JoinPage';
import { LoginPage } from '../pages/LoginPage';
import { NewProjectPage } from '../pages/NewProjectPage';
import { NewTaskPage } from '../pages/NewTaskPage';
import { ProjectsPage } from '../pages/ProjectsPage';
import { RescuePage } from '../pages/RescuePage';
import { SchedulePage } from '../pages/SchedulePage';
import { SignalsPage } from '../pages/SignalsPage';
import { TaskPage } from '../pages/TaskPage';
import { TodayPage } from '../pages/TodayPage';
function numericId(value) {
    const id = /^[1-9]\d*$/.test(value || '') ? Number(value) : NaN;
    if (!Number.isSafeInteger(id))
        throw new Response(null, { status: 404 });
    return id;
}
const forProject = (load) => ({ params, request }) => load(numericId(params.projectId), request.signal);
/** 작업이 없는 프로젝트의 RESCUE는 오류가 아니라 빈 화면으로 안내한다. */
const loadRescue = forProject(async (id, signal) => {
    try {
        return await riskApi.rescue(id, signal);
    }
    catch (error) {
        if (error instanceof ApiError && error.status === 400)
            return null;
        throw error;
    }
});
async function loadTask({ params, request }) {
    const projectId = numericId(params.projectId), taskId = numericId(params.taskId);
    const [history, dependencies] = await Promise.all([progressApi.list(projectId, taskId, request.signal), tasksApi.dependencies(projectId, taskId, request.signal)]);
    return { history, dependencies };
}
const loading = <p className="empty" role="status">불러오는 중…</p>;
export const router = createBrowserRouter([{
        element: <Layout />,
        hydrateFallbackElement: <p className="empty" role="status">불러오는 중…</p>,
        children: [{
                errorElement: <RouteError />,
                children: [
                    { index: true, loader: () => redirect('/projects'), element: loading },
                    { path: 'login', element: <LoginPage key="login" /> },
                    { path: 'signup', element: <LoginPage key="signup" signUp /> },
                    { path: 'join/:code', loader: ({ params, request }) => invitesApi.preview(params.code, request.signal), element: <JoinPage />, hydrateFallbackElement: loading },
                    { path: 'projects', loader: ({ request }) => projectsApi.list(request.signal), element: <ProjectsPage />, hydrateFallbackElement: loading },
                    { path: 'projects/new', loader: () => getToken() ? null : redirect(loginPath('/projects/new')), element: <NewProjectPage /> },
                    { path: 'projects/:projectId', loader: forProject(planApi.overview), element: <ProjectLayout />, hydrateFallbackElement: loading, children: [{
                                errorElement: <RouteError />,
                                children: [
                                    { index: true, element: <SchedulePage /> },
                                    { path: 'assignment', element: <AssignmentPage /> },
                                    { path: 'tasks/new', element: <NewTaskPage /> },
                                    { path: 'tasks/:taskId', loader: loadTask, element: <TaskPage /> },
                                    { path: 'today', loader: forProject(planApi.today), element: <TodayPage /> },
                                    { path: 'rescue', loader: loadRescue, element: <RescuePage /> },
                                    { path: 'history', loader: forProject(riskApi.history), element: <HistoryPage /> },
                                    { path: 'signals', loader: forProject(riskApi.signals), element: <SignalsPage /> },
                                ],
                            }] },
                    { path: '*', element: <RouteError />, loader: () => { throw new Response(null, { status: 404 }); } },
                ],
            }],
    }]);
