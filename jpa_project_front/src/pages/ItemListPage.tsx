import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { itemApi } from '../api/itemApi';
import { categoryApi } from '../api/categoryApi';
import ItemCard from '../components/item/ItemCard';

export default function ItemListPage() {
    const navigate = useNavigate();
    const [searchParams, setSearchParams] = useSearchParams();

    // Filter States
    const [name, setName] = useState(searchParams.get('name') || '');
    const [page, setPage] = useState(0); // Page State
    const [categoryId, setCategoryId] = useState<number | undefined>(
        Number(searchParams.get('categoryId')) || undefined
    );

    // Queries
    const { data: itemsPage, isLoading } = useQuery({
        queryKey: ['items', name, categoryId, page],
        queryFn: () => itemApi.searchItems({ name, categoryId }, page),
        placeholderData: (prev) => prev // Keep previous data while fetching
    });

    const handlePageChange = (newPage: number) => {
        setPage(newPage);
        window.scrollTo(0, 0);
    };

    const { data: categoriesPage } = useQuery({
        queryKey: ['categories'],
        queryFn: categoryApi.getCategories,
    });

    const handleSearch = (e: React.FormEvent) => {
        e.preventDefault();
        // Update URL params
        const params: Record<string, string> = {};
        if (name) params.name = name;
        if (categoryId) params.categoryId = categoryId.toString();
        setSearchParams(params);
    };

    return (
        <div className="container py-8">
            <div className="flex flex-col md:flex-row gap-8">

                {/* Sidebar Filter */}
                <aside className="w-full md:w-64 flex-shrink-0 space-y-8">
                    <div>
                        <h3 className="font-bold text-gray-900 mb-4">Search</h3>
                        <form onSubmit={handleSearch} className="space-y-3">
                            <input
                                type="text"
                                placeholder="Product Name..."
                                className="w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                            />
                            <button className="w-full py-2 bg-blue-600 text-white rounded-lg font-medium hover:bg-blue-700">
                                Apply Filter
                            </button>
                        </form>
                    </div>

                    <div>
                        <h3 className="font-bold text-gray-900 mb-4">Categories</h3>
                        <ul className="space-y-2">
                            <li>
                                <button
                                    onClick={() => setCategoryId(undefined)}
                                    className={`block w-full text-left px-3 py-2 rounded-lg transition ${!categoryId ? 'bg-blue-50 text-blue-600 font-bold' : 'text-gray-600 hover:bg-gray-50'}`}
                                >
                                    All Products
                                </button>
                            </li>
                            {categoriesPage?.content.map(cat => (
                                <li key={cat.id}>
                                    <button
                                        onClick={() => setCategoryId(cat.id)}
                                        className={`block w-full text-left px-3 py-2 rounded-lg transition ${categoryId === cat.id ? 'bg-blue-50 text-blue-600 font-bold' : 'text-gray-600 hover:bg-gray-50'}`}
                                    >
                                        {cat.name} <span className="text-xs text-gray-400 ml-1">({cat.itemCount})</span>
                                    </button>
                                </li>
                            ))}
                        </ul>
                    </div>
                </aside>

                {/* Main Grid */}
                <main className="flex-1">
                    <div className="mb-6 flex justify-between items-center">
                        <h2 className="text-2xl font-bold">Products</h2>
                        <span className="text-gray-500">Total {itemsPage?.totalElements || 0} items</span>
                    </div>

                    {isLoading ? (
                        <div className="text-center py-20 text-gray-500">Loading products...</div>
                    ) : (!itemsPage || itemsPage.content.length === 0) ? (
                        <div className="text-center py-20 bg-gray-50 rounded-xl">
                            <p className="text-gray-500">No products found.</p>
                        </div>
                    ) : (
                        <>
                            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
                                {itemsPage.content.map(item => (
                                    <ItemCard
                                        key={item.id}
                                        item={item}
                                        onClick={() => navigate(`/items/${item.id}`)}
                                    />
                                ))}
                            </div>

                            {/* Pagination Controls */}
                            <div className="flex justify-center items-center space-x-4">
                                <button
                                    onClick={() => handlePageChange((itemsPage.number || 0) - 1)}
                                    disabled={itemsPage.first}
                                    className="px-4 py-2 border rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                                >
                                    Previous
                                </button>
                                <span className="text-gray-600">
                                    Page <strong className="text-gray-900">{(itemsPage.number || 0) + 1}</strong> of {itemsPage.totalPages}
                                </span>
                                <button
                                    onClick={() => handlePageChange((itemsPage.number || 0) + 1)}
                                    disabled={itemsPage.last}
                                    className="px-4 py-2 border rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                                >
                                    Next
                                </button>
                            </div>
                        </>
                    )}
                </main>
            </div>
        </div>
    );
}
