import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { orderApi } from '../api/orderApi';
import { useAuthStore } from '../store/authStore';

export default function OrdersPage() {
    const { memberId, isLoggedIn } = useAuthStore();
    const navigate = useNavigate();

    const { data: ordersPage, isLoading } = useQuery({
        queryKey: ['orders', memberId],
        queryFn: () => orderApi.getMyOrders(memberId!),
        enabled: isLoggedIn && !!memberId
    });

    if (!isLoggedIn) return <div className="p-8 text-center">Please login first.</div>;
    if (isLoading) return <div className="p-8 text-center">Loading orders...</div>;

    return (
        <div className="container py-8 max-w-4xl">
            <h2 className="text-3xl font-bold mb-8">Order History</h2>

            <div className="space-y-6">
                {(!ordersPage || ordersPage.content.length === 0) ? (
                    <div className="text-center py-12 bg-gray-50 rounded-lg text-gray-500">
                        No order history.
                    </div>
                ) : (
                    ordersPage.content.map(order => (
                        <div key={order.id} className="bg-white border rounded-xl overflow-hidden shadow-sm hover:shadow-md transition p-6 flex justify-between items-center">
                            <div>
                                <div className="flex items-center space-x-4 mb-2">
                                    <span className="font-bold text-lg text-gray-900">{new Date(order.createdAt).toLocaleDateString()}</span>
                                    <span className={`px-2 py-0.5 rounded text-xs font-bold ${order.status === 'ORDER' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                                        {order.status}
                                    </span>
                                </div>
                                <div className="text-gray-600">
                                    Order ID: #{order.id} • {order.orderItemCount} Items
                                </div>
                            </div>
                            <button
                                onClick={() => navigate(`/orders/${order.id}`)}
                                className="px-4 py-2 border border-blue-600 text-blue-600 font-bold rounded-lg hover:bg-blue-50 transition"
                            >
                                View Details &rarr;
                            </button>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
}
