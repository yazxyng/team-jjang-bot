import { request } from '../../lib/http';
export const riskApi = {
    history: (projectId, signal) => request(`/api/projects/${projectId}/risk-history`, { signal }),
    signals: (projectId, signal) => request(`/api/projects/${projectId}/signals`, { signal }),
    rescue: (projectId, signal) => request(`/api/projects/${projectId}/rescue`, { signal }),
    apply: (projectId, optionId) => request(`/api/projects/${projectId}/rescue/apply`, { method: 'POST', body: JSON.stringify({ optionId }) }),
};
