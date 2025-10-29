import { useState } from "react";
import { Button, TextField, Box, Typography, Link } from "@mui/material"; // ✅ thêm Link
import api from "../api/axiosClient";
import { useNavigate } from "react-router-dom";

export default function Register() {
    const [form, setForm] = useState({
        username: "",
        email: "",
        password: "",
    });
    const navigate = useNavigate();

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleRegister = async () => {
        try {
            await api.post("/auth/register", form);
            alert("Đăng ký thành công, mời đăng nhập!");
            navigate("/login");
        } catch (err: any) {
            alert(err.response?.data?.error || "Đăng ký thất bại");
        }
    };

    return (
        <Box sx={{ maxWidth: 400, mx: "auto", mt: 10 }}>
            <Typography variant="h5" gutterBottom>
                Đăng ký
            </Typography>
            <TextField
                fullWidth
                margin="normal"
                label="Username"
                name="username"
                value={form.username}
                onChange={handleChange}
            />
            <TextField
                fullWidth
                margin="normal"
                label="Email"
                name="email"
                value={form.email}
                onChange={handleChange}
            />
            <TextField
                fullWidth
                margin="normal"
                label="Password"
                type="password"
                name="password"
                value={form.password}
                onChange={handleChange}
            />
            <Button variant="contained" fullWidth sx={{ mt: 2 }} onClick={handleRegister}>
                Đăng ký
            </Button>

            {/* ✅ Thêm link quay về trang login */}
            <Typography variant="body2" sx={{ mt: 2, textAlign: "center" }}>
                Đã có tài khoản?{" "}
                <Link
                    component="button"
                    variant="body2"
                    onClick={() => navigate("/login")}
                >
                    Đăng nhập ngay
                </Link>
            </Typography>
        </Box>
    );
}
