import { isRouteErrorResponse, Link, useRevalidator, useRouteError } from 'react-router-dom';
import { ApiError, errorMessage } from '../lib/http';
import { Robot } from './Robot';
import { Screen } from './Screen';
export function RouteError() {
    const error = useRouteError();
    const revalidator = useRevalidator();
    const missing = (error instanceof ApiError && error.status === 404) || (isRouteErrorResponse(error) && error.status === 404);
    return <Screen title="팀장봇"><section className="empty" role="alert"><Robot/>
    <h2>{missing ? '찾는 페이지가 없어요' : '잠시 연결을 확인해 주세요'}</h2>
    <p>{missing ? '주소가 올바른지 확인하거나 프로젝트 목록으로 돌아가세요.' : errorMessage(error)}</p>
    {!missing && <button className="wide" onClick={() => void revalidator.revalidate()} disabled={revalidator.state !== 'idle'}>다시 시도</button>}
    <Link className="text-link" to="/projects">내 프로젝트 보기</Link>
  </section></Screen>;
}
