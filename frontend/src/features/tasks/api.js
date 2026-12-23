import { request } from '../../lib/http';
const path = (projectId, taskId = '') => `/api/projects/${projectId}/tasks${taskId && `/${taskId}`}`;
const send = (method, body) => ({ method, body: JSON.stringify(body) });
export const tasksApi = {
    list: (projectId, signal) => request(path(projectId), { signal }),
    create: (projectId, input) => request(path(projectId), send('POST', input)),
    update: (projectId, taskId, input) => request(path(projectId, taskId), send('PATCH', input)),
    remove: (projectId, taskId) => request(path(projectId, taskId), { method: 'DELETE' }),
    changeAssignee: (projectId, taskId, assigneeId) => request(`${path(projectId, taskId)}/assignee`, send('PATCH', { assigneeId })),
    changeExcluded: (projectId, taskId, excluded) => request(`${path(projectId, taskId)}/excluded`, send('PATCH', { excluded })),
    dependencies: (projectId, taskId, signal) => request(`${path(projectId, taskId)}/dependencies`, { signal }),
    addDependency: (projectId, taskId, input) => request(`${path(projectId, taskId)}/dependencies`, send('POST', input)),
    removeDependency: (projectId, taskId, predecessorId) => request(`${path(projectId, taskId)}/dependencies/${predecessorId}`, { method: 'DELETE' }),
};
