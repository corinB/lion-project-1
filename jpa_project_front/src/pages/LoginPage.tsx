import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { memberApi } from '../api/memberApi';
import { useAuthStore } from '../store/authStore';

export default function LoginPage() {
    const navigate = useNavigate();
    const login = useAuthStore((state) => state.login);
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState(''); // 시뮬레이션용 (검증 안 함)
    const [error, setError] = useState('');

    const handleLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        setError('');

        try {
            // 1. 이메일로 회원 검색
            const response = await memberApi.searchMembers(email);
            // 2. 결과 확인
            // 2. 결과 확인
            if (response.content && response.content.length > 0) {
                const searchResult = response.content[0];

                // 3. 상세 정보 조회 (Role 등 누락된 정보 가져오기)
                try {
                    const memberDetail = await memberApi.getMember(searchResult.id);
                    // 4. 로그인 처리 (성공)
                    login(memberDetail.id, memberDetail.name, memberDetail.role);
                    alert(`${memberDetail.name}님 환영합니다!`);
                    navigate('/');
                } catch (detailErr) {
                    console.error('Failed to fetch member detail', detailErr);
                    setError('회원 상세 정보를 불러오는데 실패했습니다.');
                }
            } else {
                setError('존재하지 않는 이메일입니다.');
            }
        } catch (err) {
            console.error(err);
            setError('로그인 처리 중 오류가 발생했습니다.');
        }
    };

    return (
        <div className="flex items-center justify-center min-h-screen bg-gray-50">
            <div className="w-full max-w-md p-8 bg-white rounded-xl shadow-lg">
                <h2 className="text-3xl font-bold text-center mb-8 text-primary">Login</h2>

                {error && <div className="p-3 mb-4 text-red-600 bg-red-100 rounded">{error}</div>}

                <form onSubmit={handleLogin} className="space-y-6">
                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                        <input
                            type="email"
                            required
                            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="minsu@example.com"
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-1">Password</label>
                        <input
                            type="password"
                            required
                            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            placeholder="Any password works"
                        />
                    </div>

                    <button
                        type="submit"
                        className="w-full py-3 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700 transition duration-200"
                    >
                        Sign In
                    </button>
                </form>

                <div className="mt-6 text-center text-sm text-gray-500">
                    Don't have an account?{' '}
                    <Link to="/signup" className="text-blue-600 hover:underline">Sign up</Link>
                </div>
            </div>
        </div>
    );
}
