# Frontend API Hook Design Specification

## 1. Overview
This document outlines the design for the frontend data fetching layer using React Query (TanStack Query). The goal is to abstract direct API calls into reusable custom hooks, ensuring consistent data management, caching, and type safety across the application.

## 2. Architecture
The architecture follows a 3-layer pattern:
1.  **API Layer (`src/api/*.ts`)**: Stateless functions that perform raw HTTP requests (Axios).
2.  **Hook Layer (`src/hooks/*.ts`)**: Custom React Query hooks that manage server state, caching, and side effects.
3.  **UI Layer (`src/components`, `src/pages`)**: Components that consume hooks to display data and trigger actions.

## 3. Hook Specifications

### 3.1 Category Hooks
**File**: `src/hooks/useCategories.ts`

#### `useCategories`
*   **Purpose**: Fetch the list of available item categories.
*   **API Function**: `categoryApi.getCategories`
*   **Query Key**: `['categories']`
*   **Configuration**:
    *   `staleTime`: 5 minutes (Categories rarely change).
    *   `refetchOnWindowFocus`: False.
*   **Return Type**: `UseQueryResult<PageResponse<CategoryResponse>, Error>`

### 3.2 Item Hooks
**File**: `src/hooks/useItems.ts`

#### `useItems`
*   **Purpose**: Fetch a paginated and filtered list of items.
*   **API Function**: `itemApi.searchItems` (or `getItems` if no condition).
*   **Parameters**:
    *   `condition`: `ItemSearchCondition` (optional)
    *   `page`: `number` (default 0)
    *   `size`: `number` (default 20)
*   **Query Key**: `['items', { ...condition, page, size }]`
*   **Return Type**: `UseQueryResult<PageResponse<ItemResponse>, Error>`
*   **Notes**: ensure `keepPreviousData: true` (or placeholderData) for smooth pagination.

#### `useItem`
*   **Purpose**: Fetch details of a single item.
*   **API Function**: `itemApi.getItem`
*   **Parameters**:
    *   `itemId`: `number`
*   **Query Key**: `['item', itemId]`
*   **Return Type**: `UseQueryResult<ItemResponse, Error>`
*   **Notes**: Enabled only when `itemId` is valid.

### 3.3 Mutation Hooks
**File**: `src/hooks/useItemMutations.ts` (or within `useItems.ts`)

#### `useCreateItem`
*   **Purpose**: Create a new item (Book, Album, or Movie).
*   **API Function**: `itemApi.createBook` | `createAlbum` | `createMovie`
*   **Parameters**: `{ type: ItemType, data: CreateRequest }`
*   **Side Effects**:
    *   Invalidate `['items']`.

#### `useUpdateItem`
*   **Purpose**: Update an existing item.
*   **API Function**: `itemApi.updateItem`
*   **Parameters**: `{ id: number, data: ItemUpdateRequest }`
*   **Side Effects**:
    *   Invalidate `['item', id]`.
    *   Invalidate `['items']`.

#### `useDeleteItem`
*   **Purpose**: Delete an item.
*   **API Function**: `itemApi.deleteItem`
*   **Parameters**: `id: number`
*   **Side Effects**:
    *   Invalidate `['items']`.

## 4. Implementation Example

```typescript
// src/hooks/useItems.ts
import { useQuery } from '@tanstack/react-query';
import { itemApi, ItemSearchCondition } from '../api/itemApi';

export const useItems = (condition: ItemSearchCondition, page = 0, size = 20) => {
  return useQuery({
    queryKey: ['items', condition, page, size],
    queryFn: () => itemApi.searchItems(condition, page, size),
    placeholderData: (previousData) => previousData,
  });
};
```
