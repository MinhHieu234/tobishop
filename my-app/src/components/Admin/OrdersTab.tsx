import React, { useState } from "react";
import {
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    Paper,
    TableContainer,
    Button,
    Chip,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    Typography,
    Box,
} from "@mui/material";
import api from "../../api/axiosClient";
import { Order } from "../../types";

interface OrderItem {
    productName: string;
    size?: string;
    quantity: number;
    price: number;
}

export default function OrdersTab({
                                      orders,
                                      reload,
                                  }: {
    orders: Order[];
    reload: () => Promise<void>;
}) {
    const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
    const [orderItems, setOrderItems] = useState<OrderItem[]>([]);
    const [open, setOpen] = useState(false);

    const formatVND = (n: number) =>
        n.toLocaleString("vi-VN", { style: "currency", currency: "VND" });

    const getStatusColor = (status: string) => {
        switch (status) {
            case "PENDING":
                return "warning";
            case "PAID":
                return "info";
            case "SHIPPED":
                return "primary";
            case "COMPLETED":
                return "success";
            case "CANCELLED":
                return "error";
            default:
                return "default";
        }
    };

    // 📦 Xem chi tiết đơn hàng
    const handleViewOrder = async (id: number) => {
        try {
            const res = await api.get(`/admin/orders/${id}`);
            const data = res.data.order || res.data;
            setSelectedOrder(data);
            setOrderItems(data.items || []);
            setOpen(true);
        } catch (err) {
            console.error("❌ Lỗi lấy chi tiết hóa đơn:", err);
        }
    };

    // 🔄 Cập nhật trạng thái đơn hàng
    const handleChangeStatus = async (id: number, currentStatus: string) => {
        const next = prompt(
            `Nhập trạng thái mới cho đơn hàng #${id} (VD: PENDING, PAID, SHIPPED, COMPLETED, CANCELLED):`,
            currentStatus
        );
        if (!next || next === currentStatus) return;

        try {
            // ✅ Gửi query param vì backend dùng @RequestParam
            await api.put(`/admin/orders/${id}/status?status=${next.toUpperCase()}`);
            alert(`✅ Đã cập nhật trạng thái đơn hàng #${id} thành ${next.toUpperCase()}`);
            reload();
        } catch (err) {
            console.error("❌ Lỗi cập nhật trạng thái:", err);
            alert("❌ Không thể cập nhật trạng thái đơn hàng!");
        }
    };

    return (
        <Box>
            <Typography variant="h6" gutterBottom>
                📋 Danh sách đơn hàng
            </Typography>

            <TableContainer component={Paper} sx={{ borderRadius: 2 }}>
                <Table>
                    <TableHead sx={{ backgroundColor: "#1976d230" }}>
                        <TableRow>
                            <TableCell><b>ID</b></TableCell>
                            <TableCell><b>Khách hàng</b></TableCell>
                            <TableCell><b>Ngày tạo</b></TableCell>
                            <TableCell><b>Trạng thái</b></TableCell>
                            <TableCell><b>Tổng tiền</b></TableCell>
                            <TableCell align="center"><b>Hành động</b></TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {orders.map((o) => (
                            <TableRow key={o.id}>
                                <TableCell>{o.id}</TableCell>
                                <TableCell>
                                    {o.customer?.fullName || o.user?.fullName || "-"}
                                    <Typography variant="body2" color="text.secondary">
                                        {o.customer?.email || o.user?.email || ""}
                                    </Typography>
                                </TableCell>
                                <TableCell>
                                    {o.createdAt || o.created_at
                                        ? new Date((o.createdAt ?? o.created_at) as string).toLocaleString("vi-VN")
                                        : "-"}
                                </TableCell>
                                <TableCell>
                                    <Chip
                                        label={o.status}
                                        color={getStatusColor(o.status) as any}
                                        sx={{ cursor: "pointer" }}
                                        onClick={() => handleChangeStatus(o.id, o.status)}
                                    />
                                </TableCell>
                                <TableCell>{formatVND(o.totalPrice)}</TableCell>
                                <TableCell align="center">
                                    <Button
                                        variant="outlined"
                                        size="small"
                                        onClick={() => handleViewOrder(o.id)}
                                    >
                                        Xem chi tiết
                                    </Button>
                                </TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </TableContainer>

            {/* 🧾 Dialog Chi tiết hóa đơn */}
            <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="md">
                <DialogTitle>🧾 Chi tiết hóa đơn #{selectedOrder?.id}</DialogTitle>
                <DialogContent dividers>
                    {selectedOrder && (
                        <>
                            <Typography>
                                <b>Khách hàng:</b>{" "}
                                {selectedOrder.customer?.fullName ||
                                    selectedOrder.user?.fullName ||
                                    "-"}
                            </Typography>
                            <Typography>
                                <b>Email:</b>{" "}
                                {selectedOrder.customer?.email ||
                                    selectedOrder.user?.email ||
                                    "-"}
                            </Typography>
                            <Typography>
                                <b>Địa chỉ:</b>{" "}
                                {selectedOrder.customer?.address ||
                                    selectedOrder.user?.address ||
                                    "-"}
                            </Typography>
                            <Typography>
                                <b>Ngày tạo:</b>{" "}
                                {selectedOrder.createdAt || selectedOrder.created_at
                                    ? new Date((selectedOrder.createdAt ?? selectedOrder.created_at) as string).toLocaleString("vi-VN")
                                    : "-"}
                            </Typography>
                            <Typography>
                                <b>Trạng thái:</b> {selectedOrder.status}
                            </Typography>

                            <Box sx={{ mt: 2 }}>
                                <Typography variant="h6" gutterBottom>
                                    🛍️ Sản phẩm trong đơn
                                </Typography>
                                <Table size="small">
                                    <TableHead>
                                        <TableRow>
                                            <TableCell>Sản phẩm</TableCell>
                                            <TableCell>Kích thước</TableCell>
                                            <TableCell>Số lượng</TableCell>
                                            <TableCell>Giá</TableCell>
                                        </TableRow>
                                    </TableHead>
                                    <TableBody>
                                        {orderItems.map((item, idx) => (
                                            <TableRow key={idx}>
                                                <TableCell>{item.productName}</TableCell>
                                                <TableCell>{item.size ?? "-"}</TableCell>
                                                <TableCell>{item.quantity}</TableCell>
                                                <TableCell>{formatVND(item.price)}</TableCell>
                                            </TableRow>
                                        ))}
                                    </TableBody>
                                </Table>

                                <Typography align="right" sx={{ mt: 2 }} variant="h6">
                                    Tổng cộng:{" "}
                                    <Typography
                                        component="span"
                                        color="primary"
                                        fontWeight="bold"
                                    >
                                        {formatVND(selectedOrder.totalPrice)}
                                    </Typography>
                                </Typography>
                            </Box>
                        </>
                    )}
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setOpen(false)}>Đóng</Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
}
