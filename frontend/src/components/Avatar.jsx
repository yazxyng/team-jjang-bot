/** 세 글자 이상이면 성을 빼고 이름 첫 글자를 보여 준다. (김민준 → 민) */
export function Avatar({ name, index }) {
    return <span className={`avatar avatar-${index % 4}`} aria-hidden="true">{(name.length > 2 ? name[1] : name[0]) || '?'}</span>;
}
