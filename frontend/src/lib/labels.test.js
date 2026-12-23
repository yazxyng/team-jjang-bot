import { describe, expect, it } from 'vitest';
import { dDay, formatDate, formatDateTime, formatDay, formatFullDate, memberName } from './labels';
describe('labels', () => {
    it('formats dates without shifting the day', () => {
        expect(formatDate('2026-10-20')).toBe('10월 20일');
        expect(formatDate('2026-10-20', true)).toBe('10월 20일 (화)');
        expect(formatFullDate('2026-10-20')).toBe('2026. 10. 20 (화)');
        expect(formatDay('2026-10-13T15:30:00Z')).toBe('10월 14일');
        expect(formatDate(null)).toBe('');
        expect(formatDateTime('2026-10-19T15:30:00Z')).toContain('10월 20일');
    });
    it('counts down to the deadline', () => {
        expect([0, 1, 2, 15].map(dDay)).toEqual(['마감 지남', 'D-DAY', 'D-1', 'D-14']);
    });
    it('falls back when nobody is assigned', () => {
        expect(memberName([{ id: 1, name: '민준' }], 1)).toBe('민준');
        expect(memberName([], null)).toBe('미배정');
    });
});
