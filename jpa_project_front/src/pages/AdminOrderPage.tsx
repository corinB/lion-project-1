import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { orderApi } from '../api/orderApi';
import { useAuthStore } from '../store/authStore';

export default function AdminOrderPage() {
    const { role } = useAuthStore();
    const navigate = useNavigate();

    const { data: ordersPage, isLoading } = useQuery({
        queryKey: ['admin-orders'],
        queryFn: () => orderApi.getAllOrders(),
        enabled: role === 'ADMIN'
    });

    if (role !== 'ADMIN') return <div className="p-8 text-center text-red-600">Access Denied</div>;
    if (isLoading) return <div className="p-8 text-center">Loading all orders...</div>;

    return (
        <div className="container py-8 max-w-6xl">
            <h2 className="text-3xl font-bold mb-8">Admin: Order Management</h2>

            <div className="bg-white border rounded-xl overflow-hidden shadow-sm">
                <table className="w-full text-left">
                    <thead className="bg-gray-100 border-b">
                        <tr>
                            <th className="p-4">Order ID</th>
                            <th className="p-4">Member</th>
                            <th className="p-4">Date</th>
                            <th className="p-4">Items</th>
                            <th className="p-4">Status</th>
                            <th className="p-4">Action</th>
                        </tr>
                    </thead>
                    <tbody className="divide-y">
                        {ordersPage?.content.map(order => (
                            <tr key={order.id} className="hover:bg-gray-50">
                                <td className="p-4 font-mono text-sm">#{order.id}</td>
                                <td className="p-4 font-bold">{order.memberName}</td>
                                <td className="p-4 text-gray-500">{new Date(order.createdAt).toLocaleDateString()}</td>
                                <td className="p-4">{order.orderItemCount} Items</td>
                                <td className="p-4">
                                    <span className={`px-2 py-1 rounded text-xs font-bold ${order.status === 'ORDER' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                                        {order.status}
                                    </span>
                                </td>
                                <td className="p-4">
                                    <button
                                        onClick={() => navigate(`/orders/${order.id}`)}
                                        className="px-3 py-1 border border-blue-600 text-blue-600 rounded hover:bg-blue-50 text-sm font-bold"
                                    >
                                        Manage
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
}
