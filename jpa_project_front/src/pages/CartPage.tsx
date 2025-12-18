import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { cartApi } from '../api/cartApi';
import { useAuthStore } from '../store/authStore';

export default function CartPage() {
    const navigate = useNavigate();
    const { memberId, isLoggedIn } = useAuthStore();
    const queryClient = useQueryClient();

    // Queries
    const { data: cartItems, isLoading } = useQuery({
        queryKey: ['cart', memberId],
        queryFn: () => cartApi.getCartItems(memberId!),
        enabled: isLoggedIn && !!memberId,
    });

    // Mutations
    const updateMutation = useMutation({
        mutationFn: ({ cartId, quantity }: { cartId: number, quantity: number }) =>
            cartApi.updateCartItem(memberId!, cartId, quantity),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ['cart', memberId] }),
    });

    const deleteMutation = useMutation({
        mutationFn: (cartId: number) => cartApi.deleteCartItem(memberId!, cartId),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ['cart', memberId] }),
    });

    if (!isLoggedIn) return <div className="p-8 text-center text-red-500">Please login first.</div>;
    if (isLoading) return <div className="p-8 text-center">Loading cart...</div>;

    const handleOrder = () => {
        if (!cartItems || cartItems.length === 0) {
            alert('Cart is empty');
            return;
        }

        const orderItems = cartItems.map(item => ({
            itemId: item.itemId,
            itemName: item.itemName,
            price: item.itemPrice,
            quantity: item.quantity
        }));

        const totalPrice = cartItems.reduce((sum, item) => sum + item.totalPrice, 0);
        const cartIds = cartItems.map(item => item.cartId);

        navigate('/order', {
            state: {
                orderItems,
                totalPrice,
                cartIds
            }
        });
    };

    return (
        <div className="container py-8 max-w-4xl">
            <h2 className="text-3xl font-bold mb-8">My Cart</h2>

            {(!cartItems || cartItems.length === 0) ? (
                <div className="text-center py-20 bg-gray-50 rounded-xl">
                    <p className="text-gray-500 mb-4">Your cart is empty.</p>
                    <button onClick={() => navigate('/items')} className="text-blue-600 font-bold hover:underline">
                        Go Shopping
                    </button>
                </div>
            ) : (
                <div className="bg-white rounded-xl shadow-sm border overflow-hidden">
                    <table className="w-full text-left">
                        <thead className="bg-gray-50 border-b">
                            <tr>
                                <th className="p-4 font-medium text-gray-500">Product</th>
                                <th className="p-4 font-medium text-gray-500 text-center">Quantity</th>
                                <th className="p-4 font-medium text-gray-500 text-right">Price</th>
                                <th className="p-4 font-medium text-gray-500"></th>
                            </tr>
                        </thead>
                        <tbody className="divide-y">
                            {cartItems.map(item => (
                                <tr key={item.cartId} className="group hover:bg-gray-50">
                                    <td className="p-4">
                                        <div className="font-bold text-gray-900">{item.itemName}</div>
                                        <div className="text-xs text-blue-500">{item.itemType}</div>
                                    </td>
                                    <td className="p-4 text-center">
                                        <div className="inline-flex items-center border rounded">
                                            <button
                                                className="px-2 py-1 hover:bg-gray-200"
                                                onClick={() => updateMutation.mutate({ cartId: item.cartId, quantity: item.quantity - 1 })}
                                                disabled={item.quantity <= 1}
                                            >-</button>
                                            <span className="px-3 font-medium">{item.quantity}</span>
                                            <button
                                                className="px-2 py-1 hover:bg-gray-200"
                                                onClick={() => updateMutation.mutate({ cartId: item.cartId, quantity: item.quantity + 1 })}
                                            >+</button>
                                        </div>
                                    </td>
                                    <td className="p-4 text-right font-bold">
                                        {item.totalPrice.toLocaleString()}원
                                    </td>
                                    <td className="p-4 text-right">
                                        <button
                                            onClick={() => deleteMutation.mutate(item.cartId)}
                                            className="text-red-400 hover:text-red-600 text-sm font-medium"
                                        >
                                            Remove
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                        <tfoot className="bg-gray-50">
                            <tr>
                                <td colSpan={2} className="p-4 text-right font-bold text-gray-600">Total</td>
                                <td className="p-4 text-right font-bold text-xl text-blue-600">
                                    {cartItems.reduce((sum, item) => sum + item.totalPrice, 0).toLocaleString()}원
                                </td>
                                <td></td>
                            </tr>
                        </tfoot>
                    </table>

                    <div className="p-6 flex justify-end">
                        <button
                            onClick={handleOrder}
                            className="px-8 py-3 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700 shadow-lg hover:shadow-xl transition transform hover:-translate-y-0.5"
                        >
                            Checkout
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}
