import { Link, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';

export default function Header() {
    const { isLoggedIn, name, role, logout } = useAuthStore();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/');
    };

    return (
        <header className="bg-white border-b sticky top-0 z-50">
            <div className="container h-16 flex items-center justify-between">
                <Link to="/" className="text-2xl font-bold text-blue-600">JPA Shop</Link>

                <nav className="flex items-center space-x-6 text-sm font-medium text-gray-600">
                    <Link to="/items" className="hover:text-blue-600 transition">Products</Link>

                    {isLoggedIn ? (
                        <>
                            <Link to="/cart" className="hover:text-blue-600 transition">Cart</Link>
                            <Link to="/orders" className="hover:text-blue-600 transition">Order History</Link>
                            {role === 'ADMIN' && (
                                <Link to="/admin" className="text-red-600 font-bold hover:text-red-700 transition">Admin Mode</Link>
                            )}
                            <div className="flex items-center space-x-3 ml-4 pl-4 border-l">
                                <span className="text-gray-900 font-bold">{name}님</span>
                                <button onClick={handleLogout} className="text-red-500 hover:text-red-600">Logout</button>
                            </div>
                        </>
                    ) : (
                        <div className="space-x-4">
                            <Link to="/login" className="px-4 py-2 bg-gray-100 rounded-lg hover:bg-gray-200 transition text-gray-900">Login</Link>
                            <Link to="/signup" className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">Sign Up</Link>
                        </div>
                    )}
                </nav>
            </div>
        </header>
    );
}
