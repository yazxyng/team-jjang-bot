const PATHS = {
    back: 'M15 5l-7 7 7 7', next: 'M9 6l6 6-6 6', check: 'M6 12.500l4 4 8-9',
    calendar: 'M4 8a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2zM4 10.500h16M8 3.500v4M16 3.500v4',
    bell: 'M6 16.500V11a6 6 0 0 1 12 0v5.500l1.500 1.500h-15zM10 20.500h4',
    EXCLUDE: 'M12 3.500a8.500 8.500 0 1 0 0 17 8.500 8.500 0 0 0 0-17zM8.500 12h7',
    REASSIGN: 'M4 8.500h15l-4-4M20 15.500H5l4 4', PARALLEL: 'M4.500 9h15M4.500 15h15',
};
export function Icon({ name, size = 24 }) {
    return <svg className={`icon icon-${name}`} width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={name === 'PARALLEL' ? 3.500 : 2} strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={PATHS[name]}/></svg>;
}
