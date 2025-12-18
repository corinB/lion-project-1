import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { itemApi } from '../api/itemApi';
import { cartApi } from '../api/cartApi';
import { useAuthStore } from '../store/authStore';

export default function ItemDetailPage() {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const { memberId, isLoggedIn, role } = useAuthStore();
    const [quantity, setQuantity] = useState(1);
    const queryClient = useQueryClient();

    // Admin State
    const [isEditing, setIsEditing] = useState(false);
    const [editForm, setEditForm] = useState({ name: '', price: 0, stockQuantity: 0 });

    const { data: item, isLoading } = useQuery({
        queryKey: ['item', id],
        queryFn: () => itemApi.getItem(Number(id)),
        enabled: !!id,
    });

    // Initialize form when item loads
    const startEditing = () => {
        if (item) {
            setEditForm({ name: item.name, price: item.price, stockQuantity: item.stockQuantity });
            setIsEditing(true);
        }
    };

    const updateMutation = useMutation({
        mutationFn: () => itemApi.updateItem(Number(id), editForm),
        onSuccess: () => {
            alert('Item updated successfully');
            setIsEditing(false);
            queryClient.invalidateQueries({ queryKey: ['item', id] });
        },
        onError: () => alert('Failed to update item')
    });

    const deleteMutation = useMutation({
        mutationFn: () => itemApi.deleteItem(Number(id)),
        onSuccess: () => {
            alert('Item deleted');
            navigate('/items');
        },
        onError: () => alert('Failed to delete item')
    });

    const addToCartMutation = useMutation({
        mutationFn: () => cartApi.addToCart(memberId!, Number(id), quantity),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['cart', memberId] });
            if (window.confirm('Added to cart. Go to cart?')) {
                navigate('/cart');
            }
        },
        onError: () => alert('Failed to add to cart'),
    });

    const handleAddToCart = () => {
        if (!isLoggedIn) {
            alert('Please login first');
            navigate('/login');
            return;
        }
        addToCartMutation.mutate();
    };

    if (isLoading) return <div className="p-8 text-center">Loading...</div>;
    if (!item) return <div className="p-8 text-center">Item not found</div>;

    return (
        <div className="container py-8">
            <div className="bg-white rounded-xl shadow-lg overflow-hidden flex flex-col md:flex-row relative">

                {/* Admin Controls */}
                {role === 'ADMIN' && !isEditing && (
                    <div className="absolute top-4 right-4 z-10 space-x-2">
                        <button
                            onClick={startEditing}
                            className="px-4 py-2 bg-gray-900 text-white text-sm font-bold rounded-lg shadow hover:bg-black"
                        >
                            Edit Item
                        </button>
                        <button
                            onClick={() => {
                                if (window.confirm('Delete this item?')) deleteMutation.mutate();
                            }}
                            className="px-4 py-2 bg-red-600 text-white text-sm font-bold rounded-lg shadow hover:bg-red-700"
                        >
                            Delete
                        </button>
                    </div>
                )}

                {/* Basic Info */}
                <div className="md:w-1/2 p-1 bg-gray-100 flex items-center justify-center min-h-[400px]">
                    <span className="text-6xl text-gray-300 font-bold">{item.itemType}</span>
                </div>

                {/* Details */}
                <div className="md:w-1/2 p-8 flex flex-col">
                    <div className="flex-1">
                        <span className="bg-blue-100 text-blue-700 px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wide">
                            {item.itemType}
                        </span>

                        {isEditing ? (
                            <div className="mt-4 space-y-4 border p-4 rounded-xl bg-gray-50">
                                <div>
                                    <label className="block text-xs font-bold text-gray-500 mb-1">Name</label>
                                    <input
                                        className="w-full border p-2 rounded"
                                        value={editForm.name}
                                        onChange={e => setEditForm({ ...editForm, name: e.target.value })}
                                    />
                                </div>
                                <div className="flex space-x-4">
                                    <div className="flex-1">
                                        <label className="block text-xs font-bold text-gray-500 mb-1">Price</label>
                                        <input
                                            type="number"
                                            className="w-full border p-2 rounded"
                                            value={editForm.price}
                                            onChange={e => setEditForm({ ...editForm, price: Number(e.target.value) })}
                                        />
                                    </div>
                                    <div className="flex-1">
                                        <label className="block text-xs font-bold text-gray-500 mb-1">Stock</label>
                                        <input
                                            type="number"
                                            className="w-full border p-2 rounded"
                                            value={editForm.stockQuantity}
                                            onChange={e => setEditForm({ ...editForm, stockQuantity: Number(e.target.value) })}
                                        />
                                    </div>
                                </div>
                                <div className="flex justify-end space-x-2 pt-2">
                                    <button onClick={() => setIsEditing(false)} className="px-3 py-1 text-gray-500 font-bold hover:bg-gray-200 rounded">Cancel</button>
                                    <button onClick={() => updateMutation.mutate()} className="px-3 py-1 bg-blue-600 text-white font-bold rounded hover:bg-blue-700">Save Changes</button>
                                </div>
                            </div>
                        ) : (
                            <>
                                <h1 className="text-4xl font-bold text-gray-900 mt-4 mb-2">{item.name}</h1>
                                <p className="text-3xl font-bold text-blue-600 mb-8">{item.price.toLocaleString()}원</p>
                                <p className="text-gray-600 mb-4">Stock: <strong className="text-gray-900">{item.stockQuantity}</strong> available</p>
                            </>
                        )}
                    </div>

                    {!isEditing && (
                        <div className="border-t pt-8 space-y-4">
                            <div className="flex items-center space-x-4">
                                <label className="font-bold text-gray-700">Quantity</label>
                                <input
                                    type="number"
                                    min="1"
                                    max={item.stockQuantity}
                                    value={quantity}
                                    onChange={(e) => setQuantity(Number(e.target.value))}
                                    className="w-20 px-3 py-2 border rounded-lg text-center font-bold"
                                />
                            </div>

                            <div className="flex space-x-4">
                                <button
                                    onClick={handleAddToCart}
                                    className="flex-1 py-4 bg-gray-900 text-white font-bold rounded-xl hover:bg-gray-800 transition shadow-lg"
                                >
                                    Add to Cart
                                </button>
                                <button
                                    onClick={() => {
                                        if (!isLoggedIn) {
                                            alert('Please login first');
                                            navigate('/login');
                                            return;
                                        }
                                        const orderItem = {
                                            itemId: item.id,
                                            itemName: item.name,
                                            price: item.price,
                                            quantity: quantity
                                        };
                                        navigate('/order', {
                                            state: {
                                                orderItems: [orderItem],
                                                totalPrice: item.price * quantity
                                            }
                                        });
                                    }}
                                    className="flex-1 py-4 bg-blue-600 text-white font-bold rounded-xl hover:bg-blue-700 transition shadow-lg"
                                >
                                    Buy Now
                                </button>
                            </div>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}
