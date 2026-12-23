import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
const answer = (status) => new Response(null, { status });
async function load(url = 'https://api.example') {
    vi.stubEnv('VITE_API_BASE_URL', url);
    vi.resetModules();
    return import('./server');
}
beforeEach(() => vi.useFakeTimers());
afterEach(() => { vi.useRealTimers(); vi.unstubAllGlobals(); vi.unstubAllEnvs(); });
describe('sleeping server', () => {
    it('stays quiet when the server answers quickly, then skips the check until it may sleep again', async () => {
        const fetchMock = vi.fn().mockImplementation(async () => answer(401));
        vi.stubGlobal('fetch', fetchMock);
        const server = await load(), changed = vi.fn();
        server.subscribeServer(changed);
        await Promise.all([server.waitForServer(), server.waitForServer()]);
        await server.waitForServer();
        expect(fetchMock).toHaveBeenCalledTimes(1);
        expect(changed).not.toHaveBeenCalled();
        vi.advanceTimersByTime(11 * 60_000);
        await server.waitForServer();
        expect(fetchMock).toHaveBeenCalledTimes(2);
    });
    it('shows the notice while the server starts and hides it once it is up', async () => {
        vi.stubGlobal('fetch', vi.fn().mockRejectedValueOnce(new TypeError('Failed to fetch')).mockResolvedValueOnce(answer(503)).mockResolvedValue(answer(401)));
        const server = await load(), done = vi.fn();
        server.waitForServer().then(done);
        await vi.advanceTimersByTimeAsync(2_500);
        expect(server.getServerStatus()).toBe('waking');
        expect(done).not.toHaveBeenCalled();
        await vi.advanceTimersByTimeAsync(4_000);
        expect(server.getServerStatus()).toBe('ready');
        expect(done).toHaveBeenCalled();
    });
    it('gives up after a few minutes', async () => {
        vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
        const server = await load();
        server.waitForServer();
        await vi.advanceTimersByTimeAsync(5 * 60_000);
        expect(server.getServerStatus()).toBe('failed');
    });
    it('does not check a local server', async () => {
        const fetchMock = vi.fn();
        vi.stubGlobal('fetch', fetchMock);
        await (await load('http://localhost:8080')).waitForServer();
        expect(fetchMock).not.toHaveBeenCalled();
    });
});
