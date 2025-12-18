import type { ItemResponse } from '../../types/common';

interface Props {
    item: ItemResponse;
    onClick: () => void;
}

export default function ItemCard({ item, onClick }: Props) {
    return (
        <div
            onClick={onClick}
            className="bg-white rounded-xl border border-gray-100 overflow-hidden hover:shadow-lg transition-shadow duration-300 cursor-pointer group"
        >
            {/* Thumbnail Placeholder */}
            <div className="aspect-[4/3] bg-gray-200 relative overflow-hidden">
                <div className="absolute inset-0 flex items-center justify-center text-gray-400 group-hover:scale-105 transition-transform duration-500">
                    <span className="text-xl font-semibold opacity-50">{item.itemType}</span>
                </div>
            </div>

            <div className="p-4">
                <p className="text-xs font-bold text-blue-600 mb-1">{item.itemType}</p>
                <h3 className="font-bold text-gray-900 line-clamp-2 min-h-[3rem] mb-2">{item.name}</h3>

                <div className="flex items-center justify-between">
                    <span className="text-lg font-bold text-gray-900">{item.price.toLocaleString()}원</span>
                    <span className="text-xs text-gray-500">재고 {item.stockQuantity}</span>
                </div>
            </div>
        </div>
    );
}
