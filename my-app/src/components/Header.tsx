import {
    AppBar,
    Toolbar,
    Typography,
    Button,
    Box,
    Avatar,
    Menu,
    MenuItem,
    IconButton,
    InputBase,
    Badge,
} from "@mui/material";
import SearchIcon from "@mui/icons-material/Search";
import ShoppingCartIcon from "@mui/icons-material/ShoppingCart";
import { useNavigate } from "react-router-dom";
import { useSelector, useDispatch } from "react-redux";
import { RootState } from "../store/store";
import { logout } from "../store/authSlice";
import { useState, useEffect } from "react";
import api from "../api/axiosClient";

interface UserProfile {
    id: number;
    username: string;
    avatarUrl?: string;
}

export default function Header() {
    const { userId, username, role, token } = useSelector(
        (state: RootState) => state.auth
    );
    const dispatch = useDispatch();
    const navigate = useNavigate();

    const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
    const [profile, setProfile] = useState<UserProfile | null>(null);
    const [search, setSearch] = useState("");

    const open = Boolean(anchorEl);

    const handleMenuOpen = (event: React.MouseEvent<HTMLElement>) => {
        setAnchorEl(event.currentTarget);
    };
    const handleMenuClose = () => setAnchorEl(null);

    const handleLogout = () => {
        dispatch(logout());
        navigate("/login");
    };

    // ✅ Lấy thông tin người dùng
    useEffect(() => {
        if (token && userId) {
            api.get(`/users/profile/${userId}`)
                .then((res) => setProfile(res.data))
                .catch(() => setProfile(null));
        }
    }, [token, userId]);

    // ✅ Hàm xử lý tìm kiếm
    const handleSearch = (e: React.FormEvent) => {
        e.preventDefault();
        if (search.trim()) {
            navigate(`/products?keyword=${encodeURIComponent(search.trim())}`);
        }
    };

    return (
        <AppBar
            position="sticky"
            sx={{
                backgroundColor: "#000",
                color: "#fff",
                boxShadow: "0 2px 8px rgba(0,0,0,0.4)",
            }}
        >
            <Toolbar
                sx={{
                    display: "flex",
                    justifyContent: "space-between",
                    flexWrap: "wrap",
                    gap: 2,
                    px: 2,
                }}
            >
                {/* ✅ Logo + Tên shop */}
                <Box
                    sx={{
                        display: "flex",
                        alignItems: "center",
                        textDecoration: "none",
                        color: "white",
                        cursor: "pointer",
                    }}
                    onClick={() => navigate("/")}
                >

                    <Typography
                        variant="h6"
                        sx={{
                            fontWeight: "bold",
                            color: "#fdd835",
                            letterSpacing: 1,
                        }}
                    >
                        Tobi  Shop
                    </Typography>
                </Box>

                {/* ✅ Menu chính */}
                <Box sx={{ display: "flex", gap: 1, flexWrap: "wrap" }}>
                    <Button color="inherit" sx={{ fontWeight: 600 }} onClick={() => navigate("/")}>
                        Trang chủ
                    </Button>
                    <Button
                        color="inherit"
                        sx={{ fontWeight: 600 }}
                        onClick={() => navigate("/products?category=ao")}
                    >
                        Áo
                    </Button>
                    <Button
                        color="inherit"
                        sx={{ fontWeight: 600 }}
                        onClick={() => navigate("/products?category=quan")}
                    >
                        Quần
                    </Button>
                    <Button
                        color="inherit"
                        sx={{ fontWeight: 600 }}
                        onClick={() => navigate("/products?category=phukien")}
                    >
                        Phụ kiện
                    </Button>
                    {/*<Button color="inherit" sx={{ fontWeight: 600 }} onClick={() => navigate("/sale")}>*/}
                    {/*    Khuyến mãi*/}
                    {/*</Button>*/}

                    {/* ❌ Nút này bị sai đường dẫn */}
                    {/* <Button color="inherit" sx={{ fontWeight: 600 }} onClick={() => navigate("/reviews")}> */}
                    {/* ✅ Sửa lại — chỉ cho phép vào nếu user đã mua sản phẩm */}
                    <Button
                        color="inherit"
                        sx={{ fontWeight: 600 }}
                        onClick={() => navigate("/orders")}
                    >
                        Đánh giá
                    </Button>

                    {role === "ROLE_ADMIN" && (
                        <Button
                            color="inherit"
                            sx={{ fontWeight: 600, color: "#ffeb3b" }}
                            onClick={() => navigate("/admin")}
                        >
                            Quản lý Admin
                        </Button>
                    )}
                </Box>

                {/* ✅ Thanh tìm kiếm */}
                <Box
                    component="form"
                    onSubmit={handleSearch}
                    sx={{
                        display: "flex",
                        alignItems: "center",
                        backgroundColor: "#222",
                        px: 1.5,
                        py: 0.5,
                        borderRadius: 3,
                        width: { xs: "100%", sm: 230, md: 280 },
                        flexShrink: 0,
                    }}
                >
                    <SearchIcon sx={{ color: "#aaa" }} />
                    <InputBase
                        placeholder="Tìm kiếm..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                        sx={{ color: "white", ml: 1, flex: 1 }}
                    />
                </Box>

                {/* ✅ User + Giỏ hàng */}
                <Box sx={{ display: "flex", alignItems: "center", gap: 1 }}>
                    {token && role === "ROLE_USER" && (
                        <IconButton color="inherit" onClick={() => navigate("/cart")}>
                            <Badge color="error" variant="dot">
                                <ShoppingCartIcon sx={{ color: "#fdd835" }} />
                            </Badge>
                        </IconButton>
                    )}

                    {!token ? (
                        <Button
                            color="inherit"
                            variant="outlined"
                            sx={{
                                borderColor: "#fdd835",
                                color: "#fdd835",
                                fontWeight: 600,
                                "&:hover": { borderColor: "#fff", color: "#fff" },
                            }}
                            onClick={() => navigate("/login")}
                        >
                            Đăng nhập
                        </Button>
                    ) : (
                        <>
                            <IconButton onClick={handleMenuOpen} sx={{ p: 0 }}>
                                <Avatar
                                    src={
                                        profile?.avatarUrl
                                            ? `http://localhost:8080${profile.avatarUrl}`
                                            : undefined
                                    }
                                    sx={{
                                        bgcolor: "#fbc02d",
                                        width: 38,
                                        height: 38,
                                        fontWeight: 600,
                                    }}
                                >
                                    {!profile?.avatarUrl && username?.charAt(0).toUpperCase()}
                                </Avatar>
                            </IconButton>

                            <Menu
                                anchorEl={anchorEl}
                                open={open}
                                onClose={handleMenuClose}
                                anchorOrigin={{
                                    vertical: "bottom",
                                    horizontal: "right",
                                }}
                                transformOrigin={{
                                    vertical: "top",
                                    horizontal: "right",
                                }}
                            >
                                <MenuItem disabled>
                                    Xin chào, <b>{username}</b>
                                </MenuItem>

                                <MenuItem
                                    onClick={() => {
                                        handleMenuClose();
                                        navigate("/profile");
                                    }}
                                >
                                    Trang cá nhân
                                </MenuItem>

                                {/* 🧾 Thêm nút Xem hóa đơn */}
                                <MenuItem
                                    onClick={() => {
                                        handleMenuClose();
                                        navigate("/orders");
                                    }}
                                >
                                    Hóa đơn của tôi
                                </MenuItem>

                                <MenuItem onClick={handleLogout}>Đăng xuất</MenuItem>
                            </Menu>
                        </>
                    )}
                </Box>
            </Toolbar>
        </AppBar>
    );
}
