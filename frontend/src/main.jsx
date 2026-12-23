import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { RouterProvider } from 'react-router-dom';
import { router } from './app/router';
import { ServerNotice } from './components/ServerNotice';
import { waitForServer } from './lib/server';
import 'pretendard/dist/web/variable/pretendardvariable-dynamic-subset.css';
import './styles/global.css';
void waitForServer(); // 로그인 화면처럼 요청이 없는 화면에서도 미리 켠다.
createRoot(document.getElementById('root')).render(<StrictMode><ServerNotice><RouterProvider router={router}/></ServerNotice></StrictMode>);
