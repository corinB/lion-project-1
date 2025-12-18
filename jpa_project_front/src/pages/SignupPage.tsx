import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { memberApi, type MemberCreateRequest } from '../api/memberApi';

export default function SignupPage() {
    const navigate = useNavigate();
    const [formData, setFormData] = useState<MemberCreateRequest>({
        name: '',
        email: '',
        password: '',
        phone: '',
        role: 'USER',
        address: { city: '', street: '', zipCode: '' },
    });

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        if (name.startsWith('address.')) {
            const field = name.split('.')[1];
            setFormData(prev => ({
                ...prev,
                address: { ...prev.address, [field]: value }
            }));
        } else {
            setFormData(prev => ({ ...prev, [name]: value }));
        }
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            await memberApi.signup(formData);
            alert('회원가입이 완료되었습니다! 로그인해주세요.');
            navigate('/login');
        } catch (err: unknown) {
            console.error(err);
            const error = err as { response?: { data?: { message?: string } }; message?: string };
            alert('회원가입 실패: ' + (error.response?.data?.message || '알 수 없는 오류'));
        }
    };

    return (
        <div className="flex items-center justify-center min-h-screen bg-gray-50 py-12">
            <div className="w-full max-w-lg p-8 bg-white rounded-xl shadow-lg">
                <h2 className="text-3xl font-bold text-center mb-8 text-primary">Sign Up</h2>

                <form onSubmit={handleSubmit} className="space-y-4">
                    <div className="grid grid-cols-2 gap-4">
                        <div>
                            <label className="block text-sm font-medium mb-1">Name</label>
                            <input name="name" required className="w-full px-4 py-2 border rounded-lg" onChange={handleChange} />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-1">Phone</label>
                            <input name="phone" required className="w-full px-4 py-2 border rounded-lg" onChange={handleChange} />
                        </div>
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-1">Email</label>
                        <input name="email" type="email" required className="w-full px-4 py-2 border rounded-lg" onChange={handleChange} />
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-1">Password</label>
                        <input name="password" type="password" required className="w-full px-4 py-2 border rounded-lg" onChange={handleChange} />
                    </div>

                    <div className="pt-2 border-t mt-4">
                        <h3 className="text-sm font-semibold text-gray-500 mb-2">Address</h3>
                        <div className="space-y-3">
                            <input name="address.city" placeholder="City (e.g. Seoul)" required className="w-full px-4 py-2 border rounded-lg" onChange={handleChange} />
                            <input name="address.street" placeholder="Street (e.g. Gangnam-daero)" required className="w-full px-4 py-2 border rounded-lg" onChange={handleChange} />
                            <input name="address.zipCode" placeholder="Zip Code" required className="w-full px-4 py-2 border rounded-lg" onChange={handleChange} />
                        </div>
                    </div>

                    <button type="submit" className="w-full py-3 mt-6 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700 transition">
                        Create Account
                    </button>
                </form>

                <div className="mt-4 text-center">
                    <Link to="/login" className="text-sm text-blue-600 hover:underline">Back to Login</Link>
                </div>
            </div>
        </div>
    );
}
