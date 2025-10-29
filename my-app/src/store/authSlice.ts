import { createSlice, PayloadAction } from "@reduxjs/toolkit";

interface AuthState {
    token: string | null;
    userId: number | null;
    username: string | null;
    role: string | null;
}

const initialState: AuthState = {
    token: localStorage.getItem("token"),
    userId: localStorage.getItem("userId")
        ? Number(localStorage.getItem("userId"))
        : null,
    username: localStorage.getItem("username"),
    role: localStorage.getItem("role"),
};

const authSlice = createSlice({
    name: "auth",
    initialState,
    reducers: {
        loginSuccess: (
            state,
            action: PayloadAction<{
                token: string;
                userId: number;
                username: string;
                role: string;
            }>
        ) => {
            state.token = action.payload.token;
            state.userId = action.payload.userId;
            state.username = action.payload.username;
            state.role = action.payload.role;

            // Lưu vào localStorage
            localStorage.setItem("token", action.payload.token);
            localStorage.setItem("userId", String(action.payload.userId));
            localStorage.setItem("username", action.payload.username);
            localStorage.setItem("role", action.payload.role);
        },
        logout: (state) => {
            state.token = null;
            state.userId = null;
            state.username = null;
            state.role = null;
            localStorage.clear();
        },
    },
});

export const { loginSuccess, logout } = authSlice.actions;
export default authSlice.reducer;
