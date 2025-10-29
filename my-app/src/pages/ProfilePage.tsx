import { useEffect, useState } from "react";
import { useSelector } from "react-redux";
import { RootState } from "../store/store";
import api from "../api/axiosClient";
import {
    Box,
    Typography,
    TextField,
    Button,
    Avatar,
} from "@mui/material";

interface Profile {
    id: number;
    username: string;
    email: string;
    fullName?: string;
    phone?: string;
    address?: string;
    avatarUrl?: string;
}

export default function ProfilePage() {
    const { userId } = useSelector((state: RootState) => state.auth);
    const [profile, setProfile] = useState<Profile | null>(null);
    const [file, setFile] = useState<File | null>(null);

    const loadProfile = async () => {
        try {
            const res = await api.get(`/users/profile/${userId}`);
            setProfile(res.data);
        } catch (err: any) {
            alert(err.response?.data?.error || "Lỗi tải profile");
        }
    };

    const handleSave = async () => {
        if (!profile) return;

        try {
            const formData = new FormData();
            formData.append("fullName", profile.fullName || "");
            formData.append("email", profile.email || "");
            formData.append("phone", profile.phone || "");
            formData.append("address", profile.address || "");
            if (file) {
                formData.append("avatar", file); // ảnh mới
            }

            await api.put(`/users/profile/${userId}`, formData);
            alert("Cập nhật thành công!");
            loadProfile();
        } catch (err: any) {
            alert(err.response?.data?.error || "Lỗi cập nhật");
        }
    };

    const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        if (e.target.files && e.target.files[0]) {
            const selected = e.target.files[0];
            setFile(selected);
            setProfile((prev) =>
                prev ? { ...prev, avatarUrl: URL.createObjectURL(selected) } : prev
            );
        }
    };

    useEffect(() => {
        loadProfile();
    }, []);

    if (!profile) return <Typography>Đang tải...</Typography>;

    // 👇 build URL avatar đầy đủ, tránh cache
    const avatarSrc = profile.avatarUrl
        ? `http://localhost:8080${profile.avatarUrl}?t=${new Date().getTime()}`
        : "";

    return (
        <Box sx={{ maxWidth: 600, mx: "auto", p: 3, textAlign: "center" }}>
            <Typography variant="h4" gutterBottom>
                👤 Thông tin cá nhân
            </Typography>

            <Avatar
                src={avatarSrc}
                sx={{ width: 100, height: 100, mx: "auto", mb: 2 }}
            />
            <Button variant="outlined" component="label" sx={{ mb: 3 }}>
                Chọn ảnh đại diện
                <input hidden type="file" accept="image/*" onChange={handleFileChange} />
            </Button>

            <TextField
                label="Họ tên"
                fullWidth
                margin="normal"
                value={profile.fullName || ""}
                onChange={(e) => setProfile({ ...profile, fullName: e.target.value })}
            />
            <TextField
                label="Email"
                fullWidth
                margin="normal"
                value={profile.email || ""}
                onChange={(e) => setProfile({ ...profile, email: e.target.value })}
            />
            <TextField
                label="Số điện thoại"
                fullWidth
                margin="normal"
                value={profile.phone || ""}
                onChange={(e) => setProfile({ ...profile, phone: e.target.value })}
            />
            <TextField
                label="Địa chỉ"
                fullWidth
                margin="normal"
                value={profile.address || ""}
                onChange={(e) => setProfile({ ...profile, address: e.target.value })}
            />

            <Button variant="contained" fullWidth sx={{ mt: 2 }} onClick={handleSave}>
                Lưu thay đổi
            </Button>
        </Box>
    );
}
