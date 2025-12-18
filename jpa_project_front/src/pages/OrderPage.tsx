import { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { orderApi } from '../api/orderApi';
import { useAuthStore } from '../store/authStore';
import type { Address } from '../types/common';

interface OrderItemState {
    itemId: number;
    itemName: string;
    price: number;
    quantity: number;
}

interface OrderPageState {
    orderItems: OrderItemState[];
    totalPrice: number;
    cartIds?: number[]; // 장바구니에서 왔을 경우
}

export default function OrderPage() {
    const navigate = useNavigate();
    const location = useLocation();
    const { memberId, isLoggedIn } = useAuthStore();
    const queryClient = useQueryClient();

    const state = location.state as OrderPageState;

    const [address, setAddress] = useState<Address>({
        city: '',
        street: '',
        zipCode: ''
    });

    useEffect(() => {
        if (!isLoggedIn) {
            alert('Login required');
            navigate('/login');
        }
        if (!state || !state.orderItems) {
            alert('Invalid access');
            navigate('/items');
        }
    }, [isLoggedIn, state, navigate]);

    const orderMutation = useMutation({
        mutationFn: async () => {
            if (!isEmptyAddress(address)) {
                throw new Error('Please enter full address');
            }

            const deliveryAddress = address;

            if (state.cartIds && state.cartIds.length > 0) {
                // 장바구니 주문
                return orderApi.createOrderFromCart({
                    memberId: memberId!,
                    cartIds: state.cartIds,
                    deliveryAddress
                });
            } else {
                // 단건/직접 주문
                return orderApi.createOrder({
                    memberId: memberId!,
                    deliveryAddress,
                    orderItems: state.orderItems.map(item => ({
                        itemId: item.itemId,
                        quantity: item.quantity,
                        orderPrice: item.price
                    }))
                });
            }
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['cart'] }); // 장바구니 비우기 효과
            queryClient.invalidateQueries({ queryKey: ['orders'] }); // 주문 내역 갱신
            alert('Order Placed Successfully!');
            navigate('/orders'); // 주문 내역으로 이동
        },
        onError: (error: Error) => {
            console.error(error);
            alert('Order Failed: ' + (error.message || 'Unknown error'));
        }
    });

    const isEmptyAddress = (addr: Address) => {
        return addr.city && addr.street && addr.zipCode;
    };

    if (!state) return null;

    return (
        <div className="container py-8 max-w-3xl">
            <h2 className="text-3xl font-bold mb-8">Checkout</h2>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                {/* Shipping Info */}
                <div className="space-y-6">
                    <h3 className="text-xl font-bold border-b pb-2">Shipping Information</h3>

                    <div>
                        <label className="block text-sm font-medium mb-1">City</label>
                        <input
                            value={address.city}
                            onChange={e => setAddress({ ...address, city: e.target.value })}
                            className="w-full px-4 py-2 border rounded-lg"
                            placeholder="Enter City"
                        />
                    </div>
                    <div>
                        <label className="block text-sm font-medium mb-1">Street</label>
                        <input
                            value={address.street}
                            onChange={e => setAddress({ ...address, street: e.target.value })}
                            className="w-full px-4 py-2 border rounded-lg"
                            placeholder="Enter Street"
                        />
                    </div>
                    <div>
                        <label className="block text-sm font-medium mb-1">Zip Code</label>
                        <input
                            value={address.zipCode}
                            onChange={e => setAddress({ ...address, zipCode: e.target.value })}
                            className="w-full px-4 py-2 border rounded-lg"
                            placeholder="Enter Zip Code"
                        />
                    </div>
                </div>

                {/* Order Summary */}
                <div className="bg-gray-50 p-6 rounded-xl h-fit">
                    <h3 className="text-xl font-bold mb-4">Order Summary</h3>
                    <div className="space-y-4 mb-6 max-h-60 overflow-y-auto pr-2">
                        {state.orderItems.map((item, idx) => (
                            <div key={idx} className="flex justify-between text-sm">
                                <div>
                                    <span className="font-medium text-gray-900">{item.itemName}</span>
                                    <div className="text-gray-500">x {item.quantity}</div>
                                </div>
                                <div className="font-bold">{(item.price * item.quantity).toLocaleString()}원</div>
                            </div>
                        ))}
                    </div>

                    <div className="border-t pt-4 flex justify-between items-center mb-6">
                        <span className="text-lg font-bold">Total</span>
                        <span className="text-2xl font-bold text-blue-600">{state.totalPrice.toLocaleString()}원</span>
                    </div>

                    <button
                        onClick={() => orderMutation.mutate()}
                        disabled={orderMutation.isPending}
                        className="w-full py-3 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700 transition shadow-lg disabled:opacity-50"
                    >
                        {orderMutation.isPending ? 'Processing...' : 'Place Order'}
                    </button>
                </div>
            </div>
        </div>
    );
}
