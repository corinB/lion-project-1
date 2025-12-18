import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface AuthState {
    memberId: number | null;
    name: string | null;
    role: string | null;
    isLoggedIn: boolean;

    login: (memberId: number, name: string, role: string) => void;
    logout: () => void;
}

export const useAuthStore = create<AuthState>()(
    persist(
        (set) => ({
            memberId: null,
            name: null,
            role: null,
            isLoggedIn: false,

            login: (memberId, name, role) => set({ memberId, name, role, isLoggedIn: true }),
            logout: () => set({ memberId: null, name: null, role: null, isLoggedIn: false }),
        }),
        {
            name: 'auth-storage', // localStorage key
        }
    )
);
