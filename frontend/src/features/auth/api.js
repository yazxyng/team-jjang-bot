import { request } from '../../lib/http';
const post = (path, input) => request(path, { method: 'POST', body: input && JSON.stringify(input) });
export const authApi = {
    signUp: (input) => post('/api/auth/signup', input),
    login: (input) => post('/api/auth/login', input),
    logout: () => post('/api/auth/logout'),
};
export const invitesApi = {
    code: (projectId) => post(`/api/projects/${projectId}/invite`),
    preview: (code, signal) => request(`/api/invites/${encodeURIComponent(code)}`, { signal }),
    join: (code) => post(`/api/invites/${encodeURIComponent(code)}`),
};
