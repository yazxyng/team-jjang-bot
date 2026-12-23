import { describe, expect, it } from 'vitest';
import { loginPath, safeNext } from './session';
describe('login redirect', () => {
    it('returns to the page that required login', () => {
        const next = new URL(loginPath('/projects/3/today?a=1'), 'http://localhost').searchParams.get('next');
        expect(safeNext(next)).toBe('/projects/3/today?a=1');
    });
    it('never leaves the app', () => {
        for (const next of [null, '', 'https://evil.example', '//evil.example', '/\\evil.example', 'javascript:alert(1)'])
            expect(safeNext(next)).toBe('/projects');
    });
});
