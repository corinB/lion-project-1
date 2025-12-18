import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { itemApi } from '../api/itemApi';
import { useAuthStore } from '../store/authStore';

type ItemType = 'BOOK' | 'ALBUM' | 'MOVIE';

export default function AdminItemPage() {
    const { role } = useAuthStore();
    const queryClient = useQueryClient();
    const [page] = useState(0);

    // Modal State
    const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
    const [createType, setCreateType] = useState<ItemType>('BOOK');

    // Form State
    const [formData, setFormData] = useState({
        name: '', price: 0, stockQuantity: 10,
        author: '', isbn: '',
        artist: '', etc: '',
        director: '', actor: ''
    });

    const { data: itemsPage, isLoading } = useQuery({
        queryKey: ['admin-items', page],
        queryFn: () => itemApi.getItems(page, 20),
    });

    // Delete Mutation
    const deleteMutation = useMutation({
        mutationFn: (id: number) => itemApi.deleteItem(id),
        onSuccess: () => {
            alert('Deleted successfully');
            queryClient.invalidateQueries({ queryKey: ['admin-items'] });
        },
        onError: (err: Error) => alert('Failed to delete: ' + err.message)
    });

    // Create Mutation
    const createMutation = useMutation({
        mutationFn: async () => {
            const base = { name: formData.name, price: Number(formData.price), stockQuantity: Number(formData.stockQuantity) };
            if (createType === 'BOOK') {
                return itemApi.createBook({ ...base, author: formData.author, isbn: formData.isbn });
            } else if (createType === 'ALBUM') {
                return itemApi.createAlbum({ ...base, artist: formData.artist, etc: formData.etc });
            } else {
                return itemApi.createMovie({ ...base, director: formData.director, actor: formData.actor });
            }
        },
        onSuccess: () => {
            alert('Created successfully');
            setIsCreateModalOpen(false);
            setFormData({
                name: '', price: 0, stockQuantity: 10,
                author: '', isbn: '',
                artist: '', etc: '',
                director: '', actor: ''
            });
            queryClient.invalidateQueries({ queryKey: ['admin-items'] });
        },
        onError: (err: Error) => alert('Failed to create: ' + err.message)
    });

    if (role !== 'ADMIN') {
        return <div className="p-8 text-center text-red-600 font-bold">Access Denied: Admins Only</div>;
    }

    if (isLoading) return <div className="p-8 text-center">Loading...</div>;

    return (
        <div className="container py-8">
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-3xl font-bold">Admin: Application Management</h2>
                <button
                    onClick={() => setIsCreateModalOpen(true)}
                    className="px-6 py-2 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700 transition"
                >
                    + Add New Item
                </button>
            </div>

            {/* Item Table */}
            <div className="bg-white border rounded-xl overflow-hidden shadow-sm">
                <table className="w-full text-left">
                    <thead className="bg-gray-100 border-b">
                        <tr>
                            <th className="p-4">ID</th>
                            <th className="p-4">Type</th>
                            <th className="p-4">Name</th>
                            <th className="p-4">Price</th>
                            <th className="p-4">Stock</th>
                            <th className="p-4 text-center">Actions</th>
                        </tr>
                    </thead>
                    <tbody className="divide-y">
                        {itemsPage?.content.map(item => (
                            <tr key={item.id} className="hover:bg-gray-50">
                                <td className="p-4 text-gray-500">#{item.id}</td>
                                <td className="p-4">
                                    <span className="text-xs font-bold px-2 py-1 bg-gray-200 rounded">{item.itemType}</span>
                                </td>
                                <td className="p-4 font-bold">{item.name}</td>
                                <td className="p-4">{item.price.toLocaleString()}원</td>
                                <td className="p-4">{item.stockQuantity} ea</td>
                                <td className="p-4 text-center space-x-2">
                                    <button
                                        onClick={() => {
                                            const qty = prompt("Update Stock (Enter new quantity):", String(item.stockQuantity));
                                            if (qty !== null) {
                                                itemApi.updateItem(item.id, { name: item.name, price: item.price, stockQuantity: Number(qty) })
                                                    .then(() => {
                                                        alert('Stock updated');
                                                        queryClient.invalidateQueries({ queryKey: ['admin-items'] });
                                                    });
                                            }
                                        }}
                                        className="px-3 py-1 border rounded hover:bg-gray-100 text-sm"
                                    >
                                        Edit Stock
                                    </button>
                                    <button
                                        onClick={() => {
                                            if (window.confirm(`Delete ${item.name}?`)) deleteMutation.mutate(item.id);
                                        }}
                                        className="px-3 py-1 bg-red-50 text-red-600 rounded hover:bg-red-100 text-sm font-bold"
                                    >
                                        Delete
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            {/* Create Modal */}
            {isCreateModalOpen && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
                    <div className="bg-white rounded-xl p-8 w-full max-w-lg shadow-2xl">
                        <h3 className="text-2xl font-bold mb-6">Add New Item</h3>

                        {/* Type Selection */}
                        <div className="flex space-x-4 mb-6">
                            {(['BOOK', 'ALBUM', 'MOVIE'] as ItemType[]).map(type => (
                                <button
                                    key={type}
                                    onClick={() => setCreateType(type)}
                                    className={`flex-1 py-2 rounded-lg font-bold border ${createType === type ? 'bg-blue-600 text-white border-blue-600' : 'bg-gray-50 text-gray-500'}`}
                                >
                                    {type}
                                </button>
                            ))}
                        </div>

                        {/* Common Fields */}
                        <div className="space-y-4 mb-6">
                            <input
                                placeholder="Item Name"
                                className="w-full border p-3 rounded"
                                value={formData.name} onChange={e => setFormData({ ...formData, name: e.target.value })}
                            />
                            <div className="flex space-x-4">
                                <input
                                    type="number" placeholder="Price"
                                    className="w-full border p-3 rounded"
                                    value={formData.price} onChange={e => setFormData({ ...formData, price: Number(e.target.value) })}
                                />
                                <input
                                    type="number" placeholder="Stock"
                                    className="w-full border p-3 rounded"
                                    value={formData.stockQuantity} onChange={e => setFormData({ ...formData, stockQuantity: Number(e.target.value) })}
                                />
                            </div>
                        </div>

                        {/* Specific Fields */}
                        <div className="space-y-4 mb-8 bg-gray-50 p-4 rounded-lg">
                            {createType === 'BOOK' && (
                                <>
                                    <input placeholder="Author" className="w-full border p-2 rounded" value={formData.author} onChange={e => setFormData({ ...formData, author: e.target.value })} />
                                    <input placeholder="ISBN" className="w-full border p-2 rounded" value={formData.isbn} onChange={e => setFormData({ ...formData, isbn: e.target.value })} />
                                </>
                            )}
                            {createType === 'ALBUM' && (
                                <>
                                    <input placeholder="Artist" className="w-full border p-2 rounded" value={formData.artist} onChange={e => setFormData({ ...formData, artist: e.target.value })} />
                                    <input placeholder="Etc" className="w-full border p-2 rounded" value={formData.etc} onChange={e => setFormData({ ...formData, etc: e.target.value })} />
                                </>
                            )}
                            {createType === 'MOVIE' && (
                                <>
                                    <input placeholder="Director" className="w-full border p-2 rounded" value={formData.director} onChange={e => setFormData({ ...formData, director: e.target.value })} />
                                    <input placeholder="Actor" className="w-full border p-2 rounded" value={formData.actor} onChange={e => setFormData({ ...formData, actor: e.target.value })} />
                                </>
                            )}
                        </div>

                        <div className="flex justify-end space-x-3">
                            <button onClick={() => setIsCreateModalOpen(false)} className="px-5 py-3 text-gray-500 font-bold hover:bg-gray-100 rounded-lg">Cancel</button>
                            <button onClick={() => createMutation.mutate()} className="px-5 py-3 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700">Create Item</button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}
