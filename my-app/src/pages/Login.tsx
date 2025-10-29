import { useState } from "react";
import { useDispatch } from "react-redux";
import { Button, TextField, Box, Typography, Link } from "@mui/material"; // ✅ thêm Link
import api from "../api/axiosClient";
import { loginSuccess } from "../store/authSlice";
import { useNavigate } from "react-router-dom";

export default function Login() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const dispatch = useDispatch();
    const navigate = useNavigate();

    const handleLogin = async () => {
        try {
            const res = await api.post("/auth/login", { username, password });

            dispatch(
                loginSuccess({
                    token: res.data.token,
                    userId: res.data.userId, // ✅ thêm userId
                    username: res.data.username,
                    role: res.data.role,
                })
            );

            navigate("/"); // về home
        } catch (err: any) {
            alert(err.response?.data?.error || "Đăng nhập thất bại");
        }
    };

    return (
        <Box sx={{ maxWidth: 400, mx: "auto", mt: 10 }}>
            <Typography variant="h5" gutterBottom>
                Đăng nhập
            </Typography>
            <TextField
                fullWidth
                margin="normal"
                label="Username"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
            />
            <TextField
                fullWidth
                margin="normal"
                label="Password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
            />
            <Button variant="contained" fullWidth sx={{ mt: 2 }} onClick={handleLogin}>
                Đăng nhập
            </Button>

            {/* ✅ Thêm link sang trang đăng ký */}
            <Typography variant="body2" sx={{ mt: 2, textAlign: "center" }}>
                Chưa có tài khoản?{" "}
                <Link
                    component="button"
                    variant="body2"
                    onClick={() => navigate("/register")}
                >
                    Đăng ký ngay
                </Link>
            </Typography>
        </Box>
    );
}
