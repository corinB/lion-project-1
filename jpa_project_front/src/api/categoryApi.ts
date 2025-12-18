import { http } from './http';
import type { PageResponse, CategoryResponse } from '../types/common';

export const categoryApi = {
    getCategories: async () => {
        const response = await http.get<PageResponse<CategoryResponse>>('/api/categories', {
            params: { size: 100 }, // Fetch many
        });
        return response.data;
    },
};
