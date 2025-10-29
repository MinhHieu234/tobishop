import { useEffect, useState } from "react";
import {
    Box,
    Typography,
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    Button,
    RadioGroup,
    FormControlLabel,
    Radio,
    Paper,
    CircularProgress,
} from "@mui/material";
import api from "../api/axiosClient";
import { useSelector } from "react-redux";
import { RootState } from "../store/store";

interface CartItem {
    id: number;
    productId: number;
    productName: string;
    productPrice: number;
    quantity: number;
    size?: string;
}

interface CartDTO {
    items: CartItem[];
    total: number;
}

export default function CartPage() {
    const [cart, setCart] = useState<CartDTO | null>(null);
    const [loading, setLoading] = useState(true);
    const [paymentMethod, setPaymentMethod] = useState<"cod" | "momo">("cod");

    // ✅ Lấy username & userId từ Redux hoặc localStorage
    const { username } = useSelector((state: RootState) => state.auth);
    const userId =
        useSelector((state: RootState) => state.auth.userId) ||
        localStorage.getItem("userId");

    // ==============================
    // 🧾 Load giỏ hàng của user hiện tại
    // ==============================
    const loadCart = async () => {
        try {
            console.log("🟢 [CartPage] Gọi API /cart...");
            const res = await api.get("/cart");
            const data = res.data;
            console.log("📦 [Cart API Response]", data);

            const items: CartItem[] = Array.isArray(data)
                ? data
                : data.items || [];

            const total =
                data.total ??
                items.reduce(
                    (sum, item) => sum + item.productPrice * item.quantity,
                    0
                );

            setCart({ items, total });
        } catch (err) {
            console.error("❌ Lỗi khi tải giỏ hàng:", err);
            setCart({ items: [], total: 0 });
        } finally {
            setLoading(false);
        }
    };

    // ❌ Xóa 1 item khỏi giỏ
    const removeItem = async (id: number) => {
        try {
            await api.delete(`/cart/remove/${id}`);
            await loadCart();
        } catch (err) {
            console.error("❌ Lỗi khi xóa item:", err);
        }
    };

    // 🗑️ Xóa toàn bộ giỏ
    const clearCart = async () => {
        try {
            if (!cart) return;
            for (const item of cart.items) {
                await api.delete(`/cart/remove/${item.id}`);
            }
            await loadCart();
        } catch (err) {
            console.error("❌ Lỗi khi xóa giỏ hàng:", err);
        }
    };

    // 💳 Thanh toán
    const handleCheckout = async () => {
        if (!cart || cart.items.length === 0) {
            alert("❌ Giỏ hàng trống!");
            return;
        }

        if (!userId) {
            alert("⚠️ Không tìm thấy userId — vui lòng đăng nhập lại!");
            return;
        }

        try {
            console.log("🧾 [Checkout] userId =", userId, "method =", paymentMethod);

            // ✅ Gọi đúng API backend: /orders/{userId}/checkout
            const resOrder = await api.post(`/orders/${userId}/checkout`, {
                paymentMethod,
            });

            const { orderId, total } = resOrder.data;

            if (paymentMethod === "cod") {
                alert(`✅ Đặt hàng thành công (COD)\nMã đơn: ${orderId}`);
                await clearCart();
                return;
            }

            if (paymentMethod === "momo") {
                const resMomo = await api.post("/payment/momo/create", {
                    orderId,
                    amount: total,
                });

                const { payUrl } = resMomo.data;
                if (payUrl) {
                    localStorage.setItem("lastOrderId", orderId.toString());
                    window.location.href = payUrl;
                } else {
                    alert("❌ Không nhận được payUrl từ server!");
                }
            }
        } catch (err: any) {
            console.error("❌ Lỗi khi đặt hàng:", err);
            alert(err.response?.data?.error || "Đặt hàng thất bại!");
        }
    };

    // ==============================
    // ⚙️ Gọi API sau khi có token + username
    // ==============================
    useEffect(() => {
        const token = localStorage.getItem("token");
        if (token && username) {
            console.log("🟢 Token có sẵn:", token);
            loadCart();
        } else {
            console.warn("⚠️ Chưa có token hoặc username trong Redux!");
            setLoading(false);
        }
    }, [username]);

    // ==============================
    // 🕓 Loading UI
    // ==============================
    if (loading)
        return (
            <Box sx={{ display: "flex", justifyContent: "center", mt: 5 }}>
                <CircularProgress />
            </Box>
        );

    if (!cart || cart.items.length === 0)
        return (
            <Box sx={{ p: 3 }}>
                <Typography variant="h4" gutterBottom>
                    🛒 Giỏ hàng
                </Typography>
                <Typography>Giỏ hàng trống</Typography>
            </Box>
        );

    // ==============================
    // ✅ Hiển thị giỏ hàng
    // ==============================
    return (
        <Box sx={{ p: 3 }}>
            <Typography variant="h4" gutterBottom>
                🛒 Giỏ hàng
            </Typography>

            <Paper sx={{ overflowX: "auto" }}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>
                                <b>Sản phẩm</b>
                            </TableCell>
                            <TableCell align="center">
                                <b>Size</b>
                            </TableCell>
                            <TableCell align="right">
                                <b>Giá</b>
                            </TableCell>
                            <TableCell align="center">
                                <b>Số lượng</b>
                            </TableCell>
                            <TableCell align="right">
                                <b>Tổng</b>
                            </TableCell>
                            <TableCell align="center">
                                <b>Thao tác</b>
                            </TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {cart.items.map((item) => (
                            <TableRow key={item.id}>
                                <TableCell>{item.productName}</TableCell>
                                <TableCell align="center">{item.size || "—"}</TableCell>
                                <TableCell align="right">
                                    {item.productPrice.toLocaleString()} đ
                                </TableCell>
                                <TableCell align="center">{item.quantity}</TableCell>
                                <TableCell align="right">
                                    {(item.productPrice * item.quantity).toLocaleString()} đ
                                </TableCell>
                                <TableCell align="center">
                                    <Button color="error" onClick={() => removeItem(item.id)}>
                                        Xóa
                                    </Button>
                                </TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </Paper>

            <Typography variant="h6" sx={{ mt: 2 }}>
                Tổng cộng: {cart.total.toLocaleString()} đ
            </Typography>

            <Typography variant="subtitle1" sx={{ mt: 2 }}>
                Phương thức thanh toán:
            </Typography>
            <RadioGroup
                row
                value={paymentMethod}
                onChange={(e) =>
                    setPaymentMethod(e.target.value as "cod" | "momo")
                }
            >
                <FormControlLabel
                    value="cod"
                    control={<Radio />}
                    label="Thanh toán COD"
                />
                <FormControlLabel
                    value="momo"
                    control={<Radio />}
                    label="Thanh toán MoMo"
                />
            </RadioGroup>

            <Box sx={{ mt: 2, display: "flex", gap: 2 }}>
                <Button variant="contained" color="primary" onClick={handleCheckout}>
                    Thanh toán ({paymentMethod.toUpperCase()})
                </Button>
                <Button variant="outlined" color="error" onClick={clearCart}>
                    🗑️ Xóa giỏ hàng
                </Button>
            </Box>
        </Box>
    );
}
