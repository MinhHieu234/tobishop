import React, { useEffect, useState } from "react";
import {
    Box,
    Typography,
    Paper,
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    Chip,
    Button,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    CircularProgress,
    Container,
} from "@mui/material";
import api from "../api/axiosClient";
import { useSelector } from "react-redux";
import { RootState } from "../store/store";
import { useNavigate } from "react-router-dom";

interface OrderItem {
    product?: { id: number; name: string };
    productName?: string;
    quantity: number;
    price: number;
}

interface Order {
    id: number;
    createdAt: string | null;
    status: string;
    totalPrice: number;
    items?: OrderItem[];
}

export default function OrdersPage() {
    const [orders, setOrders] = useState<Order[]>([]);
    const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
    const [loading, setLoading] = useState(true);
    const [open, setOpen] = useState(false);

    const { userId } = useSelector((state: RootState) => state.auth);
    const navigate = useNavigate();

    const formatVND = (n: number) =>
        n.toLocaleString("vi-VN", { style: "currency", currency: "VND" });

    const getStatusColor = (status: string) => {
        switch (status?.toLowerCase()) {
            case "pending":
                return "warning";
            case "confirmed":
                return "info";
            case "completed":
            case "paid":
                return "success";
            case "cancelled":
                return "error";
            default:
                return "default";
        }
    };

    // ✅ Lấy danh sách đơn hàng của user
    useEffect(() => {
        const fetchOrders = async () => {
            try {
                if (!userId) return;
                const res = await api.get(`/orders/user/${userId}`);
                setOrders(Array.isArray(res.data) ? res.data : []);
            } catch (err) {
                console.error("❌ Lỗi lấy danh sách đơn hàng:", err);
            } finally {
                setLoading(false);
            }
        };
        fetchOrders();
    }, [userId]);

    // ✅ Xem chi tiết đơn hàng
    const handleViewDetail = async (id: number) => {
        try {
            const res = await api.get(`/orders/detail/${id}`, { params: { userId } });
            setSelectedOrder(res.data);
            setOpen(true);
        } catch (err) {
            console.error("❌ Lỗi xem chi tiết đơn hàng:", err);
        }
    };

    const handleReview = (productId: number) => {
        navigate(`/reviews/${productId}`);
    };

    if (loading)
        return (
            <Box sx={{ textAlign: "center", mt: 5 }}>
                <CircularProgress />
            </Box>
        );

    return (
        <Container maxWidth="md" sx={{ mt: 4 }}>
            <Typography variant="h4" gutterBottom>
                📦 Đơn hàng của bạn
            </Typography>

            {orders.length === 0 ? (
                <Typography color="text.secondary">
                    Bạn chưa có đơn hàng nào.
                </Typography>
            ) : (
                <Paper sx={{ mt: 2, borderRadius: 2 }}>
                    <Table>
                        <TableHead sx={{ backgroundColor: "#1976d230" }}>
                            <TableRow>
                                <TableCell>ID</TableCell>
                                <TableCell>Ngày tạo</TableCell>
                                <TableCell>Trạng thái</TableCell>
                                <TableCell>Tổng tiền</TableCell>
                                <TableCell align="center">Chi tiết</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {orders.map((o) => (
                                <TableRow key={o.id}>
                                    <TableCell>{o.id}</TableCell>
                                    <TableCell>
                                        {o.createdAt
                                            ? new Date(o.createdAt).toLocaleString("vi-VN")
                                            : "—"}
                                    </TableCell>
                                    <TableCell>
                                        <Chip
                                            label={o.status}
                                            color={getStatusColor(o.status) as any}
                                        />
                                    </TableCell>
                                    <TableCell>{formatVND(o.totalPrice)}</TableCell>
                                    <TableCell align="center">
                                        <Button
                                            variant="outlined"
                                            size="small"
                                            onClick={() => handleViewDetail(o.id)}
                                        >
                                            Xem
                                        </Button>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </Paper>
            )}

            {/* 🧾 Chi tiết đơn hàng */}
            <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="md">
                <DialogTitle>🧾 Chi tiết hóa đơn #{selectedOrder?.id}</DialogTitle>
                <DialogContent dividers>
                    {selectedOrder && (
                        <>
                            <Typography>
                                <b>Ngày tạo:</b>{" "}
                                {selectedOrder.createdAt
                                    ? new Date(selectedOrder.createdAt).toLocaleString("vi-VN")
                                    : "—"}
                            </Typography>
                            <Typography>
                                <b>Trạng thái:</b> {selectedOrder.status}
                            </Typography>
                            <Typography>
                                <b>Tổng tiền:</b> {formatVND(selectedOrder.totalPrice)}
                            </Typography>

                            <Box sx={{ mt: 2 }}>
                                <Typography variant="h6" gutterBottom>
                                    🛍️ Sản phẩm trong đơn
                                </Typography>
                                <Table size="small">
                                    <TableHead>
                                        <TableRow>
                                            <TableCell>Tên sản phẩm</TableCell>
                                            <TableCell>Số lượng</TableCell>
                                            <TableCell>Giá</TableCell>
                                            <TableCell>Đánh giá</TableCell>
                                        </TableRow>
                                    </TableHead>
                                    <TableBody>
                                        {selectedOrder.items?.map((item, idx) => (
                                            <TableRow key={idx}>
                                                <TableCell>
                                                    {item.product?.name ||
                                                        item.productName ||
                                                        "Không rõ tên"}
                                                </TableCell>
                                                <TableCell>{item.quantity}</TableCell>
                                                <TableCell>{formatVND(item.price)}</TableCell>
                                                <TableCell>
                                                    {["completed", "paid"].includes(selectedOrder.status.toLowerCase()) ? (
                                                        <Button
                                                            size="small"
                                                            color="primary"
                                                            variant="outlined"
                                                            onClick={() => handleReview((item as any).productId)}
                                                        >
                                                            Đánh giá
                                                        </Button>
                                                    ) : (
                                                        <Typography variant="body2" color="text.secondary">
                                                            —
                                                        </Typography>
                                                    )}
                                                </TableCell>
                                            </TableRow>
                                        ))}
                                    </TableBody>
                                </Table>
                            </Box>
                        </>
                    )}
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setOpen(false)}>Đóng</Button>
                </DialogActions>
            </Dialog>
        </Container>
    );
}
