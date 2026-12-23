import { useState } from 'react';
import { useRevalidator } from 'react-router-dom';
import { errorMessage } from './http';
/** 서버 상태를 바꾼 뒤 화면 데이터를 다시 불러온다. 성공하면 true를 돌려준다. */
export function useMutation() {
    const revalidator = useRevalidator();
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');
    async function run(work) {
        setBusy(true);
        setError('');
        try {
            await work();
            await revalidator.revalidate();
            return true;
        }
        catch (caught) {
            setError(errorMessage(caught));
            return false;
        }
        finally {
            setBusy(false);
        }
    }
    return { run, busy, error };
}
