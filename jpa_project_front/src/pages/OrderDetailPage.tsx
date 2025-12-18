import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { orderApi, type DeliveryStatus } from '../api/orderApi';
import { useAuthStore } from '../store/authStore';

export default function OrderDetailPage() {
    const { orderId } = useParams<{ orderId: string }>();
    const navigate = useNavigate();
    const { isLoggedIn, role } = useAuthStore();
    const queryClient = useQueryClient();

    const { data: order, isLoading, error } = useQuery({
        queryKey: ['order', orderId],
        queryFn: () => orderApi.getOrderDetail(Number(orderId)),
        enabled: isLoggedIn && !!orderId
    });

    const cancelMutation = useMutation({
        mutationFn: (id: number) => orderApi.cancelOrder(id),
        onSuccess: () => {
            alert('Order cancelled successfully.');
            queryClient.invalidateQueries({ queryKey: ['orders'] });
            queryClient.invalidateQueries({ queryKey: ['order', orderId] });
        },
        onError: (err: { message: string; response?: { data?: { message?: string } } }) => {
            alert('Failed to cancel: ' + (err.response?.data?.message || err.message));
        }
    });

    const deliveryMutation = useMutation({
        mutationFn: (status: DeliveryStatus) => orderApi.updateDeliveryStatus(Number(orderId), status),
        onSuccess: () => {
            alert('Delivery status updated.');
            queryClient.invalidateQueries({ queryKey: ['order', orderId] });
        },
        onError: () => alert('Failed to update status')
    });

    if (!isLoggedIn) return <div className="p-8 text-center">Please login first.</div>;
    if (isLoading) return <div className="p-8 text-center">Loading details...</div>;
    if (error || !order) return <div className="p-8 text-center text-red-500">Failed to load order.</div>;

    return (
        <div className="container py-8 max-w-4xl">
            <button onClick={() => navigate('/orders')} className="mb-4 text-gray-500 hover:text-gray-900">
                &larr; Back to List
            </button>

            <div className="bg-white border rounded-xl overflow-hidden shadow-sm">
                {/* Header */}
                <div className="bg-gray-50 px-8 py-6 border-b flex justify-between items-center">
                    <div>
                        <h2 className="text-2xl font-bold text-gray-900 mb-1">Order #{order.id}</h2>
                        <div className="text-sm text-gray-500">
                            Ordered on {new Date(order.createdAt).toLocaleDateString()}
                        </div>
                    </div>
                    <div className="flex items-center space-x-4">
                        <span className={`px-3 py-1 rounded-full text-sm font-bold ${order.status === 'ORDER' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                            {order.status}
                        </span>
                    </div>
                </div>

                {/* Content */}
                <div className="p-8 space-y-8">
                    {/* Items */}
                    <div>
                        <h3 className="text-lg font-bold mb-4">Order Items</h3>
                        <div className="space-y-4">
                            {order.orderItems.map((item, idx) => (
                                <div key={idx} className="flex justify-between items-center py-4 border-b last:border-0">
                                    <div className="flex items-center">
                                        <div className="w-16 h-16 bg-gray-100 rounded-lg flex items-center justify-center mr-4 text-gray-400">
                                            Img
                                        </div>
                                        <div>
                                            <div className="font-bold text-gray-900">{item.itemName}</div>
                                            <div className="text-sm text-gray-500">{item.quantity} x {item.orderPrice.toLocaleString()}원</div>
                                        </div>
                                    </div>
                                    <div className="font-bold text-lg">
                                        {item.totalPrice.toLocaleString()}원
                                    </div>
                                </div>
                            ))}
                        </div>
                        <div className="mt-4 flex justify-end items-center text-xl font-bold">
                            <span className="text-gray-500 mr-4">Total Price:</span>
                            <span className="text-blue-600">{order.totalPrice.toLocaleString()}원</span>
                        </div>
                    </div>

                    {/* Delivery Info */}
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-8 border-t pt-8">
                        <div>
                            <h3 className="text-lg font-bold mb-4">Shipping Address</h3>
                            <div className="text-gray-600 bg-gray-50 p-4 rounded-lg">
                                <p>{order.delivery.address.city}</p>
                                <p>{order.delivery.address.street}</p>
                                <p>{order.delivery.address.zipCode}</p>
                            </div>
                        </div>
                        <div>
                            <h3 className="text-lg font-bold mb-4">Delivery Status</h3>
                            <div className="flex items-center">
                                {role === 'ADMIN' ? (
                                    <select
                                        value={order.delivery.status}
                                        onChange={(e) => deliveryMutation.mutate(e.target.value as DeliveryStatus)}
                                        className="border p-2 rounded font-bold"
                                    >
                                        <option value="READY">READY</option>
                                        <option value="IN_PROGRESS">IN_PROGRESS</option>
                                        <option value="COMPLETED">COMPLETED</option>
                                        <option value="CANCELLED">CANCELLED</option>
                                    </select>
                                ) : (
                                    <span className="text-lg font-medium text-gray-900">{order.delivery.status}</span>
                                )}
                            </div>
                        </div>
                    </div>
                </div>

                {/* Actions */}
                {((order.status === 'ORDER' && order.delivery.status === 'READY') || role === 'ADMIN') && order.status !== 'CANCEL' && (
                    <div className="bg-gray-50 px-8 py-4 border-t flex justify-end">
                        <button
                            onClick={() => {
                                if (window.confirm('Are you sure you want to cancel this order?')) {
                                    cancelMutation.mutate(order.id);
                                }
                            }}
                            className="px-6 py-2 bg-red-600 text-white font-bold rounded-lg hover:bg-red-700 transition"
                        >
                            Cancel Order
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
}
