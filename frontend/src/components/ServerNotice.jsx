import { useSyncExternalStore } from 'react';
import { getServerStatus, subscribeServer } from '../lib/server';
import { Robot } from './Robot';
/** 서버가 켜지는 동안 화면 전체를 덮어 안내한다. 쓰던 내용은 뒤에 그대로 남는다. */
export function ServerNotice({ children }) {
    const status = useSyncExternalStore(subscribeServer, getServerStatus);
    const failed = status === 'failed';
    return <>
    <div inert={status !== 'ready'}>{children}</div>
    {status !== 'ready' && <div className="server-notice" role="status">
      <span className="hero-robot"><Robot/></span>
      <h2>{failed ? '서버가 켜지지 않았어요' : '서버를 켜고 있어요'}</h2>
      <p>{failed ? <>인터넷 연결을 확인하고<br/>잠시 뒤 다시 시도해 주세요.</> : <>한동안 쓰지 않아서 팀장봇이 자고 있었어요.<br/>보통 1~2분 걸리고, 켜지면 자동으로 넘어가요.</>}</p>
      {failed ? <button className="wide" onClick={() => window.location.reload()}>다시 시도하기</button> : <div className="server-progress" aria-hidden="true"><i/></div>}
    </div>}
  </>;
}
