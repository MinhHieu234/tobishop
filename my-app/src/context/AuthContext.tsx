import React, { createContext, useState, useEffect } from "react";
import axiosClient from "../api/axiosClient";

interface AuthContextType {
    user: any;
    token: string | null;
    login: (username: string, password: string) => Promise<void>;
    logout: () => void;
}

export const AuthContext = createContext<AuthContextType | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const [user, setUser] = useState<any>(null);
    const [token, setToken] = useState<string | null>(localStorage.getItem("token"));

    useEffect(() => {
        if (token) {
            axiosClient.get("/users/profile/1") // ví dụ lấy user ID = 1
                .then(res => setUser(res.data))
                .catch(() => logout());
        }
    }, [token]);

    const login = async (username: string, password: string) => {
        const res = await axiosClient.post("/auth/login", { username, password });
        setToken(res.data.token);
        localStorage.setItem("token", res.data.token);
        setUser({ username: res.data.username, role: res.data.role });
    };

    const logout = () => {
        setToken(null);
        setUser(null);
        localStorage.removeItem("token");
    };

    return (
        <AuthContext.Provider value={{ user, token, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};
