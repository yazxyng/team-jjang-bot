export function Robot({ size = 64 }) {
    return <svg className="robot" width={size} height={size} viewBox="0 0 64 64" aria-hidden="true">
    <path d="M32 8v10" stroke="#141a17" strokeWidth="2.5"/><path d="M27 5h10l-2.500 5h-5z" fill="#e79b3c"/>
    <rect x="8" y="15" width="48" height="44" rx="13" fill="#22dc48"/><rect x="15" y="26" width="34" height="24" rx="9" fill="#f4fff6"/>
    <circle cx="25" cy="36" r="3" fill="#141a17"/><circle cx="39" cy="36" r="3" fill="#141a17"/>
    <path d="M27 42.500q5 4 10 0" fill="none" stroke="#141a17" strokeWidth="2.200" strokeLinecap="round"/>
  </svg>;
}
