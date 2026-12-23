export function Robot({ size = 48 }) {
    return <svg className="robot" width={size} height={size * 1.1} viewBox="0 0 60 66" aria-hidden="true">
    <path d="M30 4v10" stroke="#141a16" strokeWidth="2.500"/><path d="M26 1h8v3l-2.500 3h-3L26 4z" fill="#e19f3c"/>
    <rect x="1" y="12" width="58" height="53" rx="16" fill="#26e33f"/><rect x="9" y="24" width="42" height="31" rx="12" fill="#f3fff5"/>
    <circle cx="21.500" cy="38" r="3.700" fill="#141a16"/><circle cx="38.500" cy="38" r="3.700" fill="#141a16"/>
    <path d="M23.500 47q6.500 5.500 13 0" fill="none" stroke="#141a16" strokeWidth="2.500" strokeLinecap="round"/>
  </svg>;
}
/** "팀장봇 추천" 앞의 작은 얼굴. */
export function RobotFace() {
    return <span className="robot-face" aria-hidden="true"><svg width="16" height="14" viewBox="0 0 16 14"><rect x="1.200" y="1.200" width="13.600" height="11.600" rx="3.600" fill="#fff" stroke="#2aa26f" strokeWidth="2.400"/><circle cx="5.700" cy="6.300" r="1" fill="#141a16"/><circle cx="10.300" cy="6.300" r="1" fill="#141a16"/><path d="M6 8.900q2 1.400 4 0" fill="none" stroke="#141a16" strokeWidth=".9" strokeLinecap="round"/></svg></span>;
}
