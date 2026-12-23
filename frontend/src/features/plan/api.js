import { request } from '../../lib/http';
export const planApi = {
    setup: (input) => request('/api/projects/setup', { method: 'POST', body: JSON.stringify(input) }),
    generate: (projectId) => request(`/api/projects/${projectId}/plan`, { method: 'POST' }),
    overview: (projectId, signal) => request(`/api/projects/${projectId}/overview`, { signal }),
    today: (projectId, signal) => request(`/api/projects/${projectId}/today`, { signal }),
};
