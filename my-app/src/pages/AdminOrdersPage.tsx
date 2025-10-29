import { useEffect, useState } from "react";
import api from "../api/axiosClient";
import {
    Box,
    Typography,
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    Select,
    MenuItem,
    Button,
    CircularProgress,
    Stack,
} from "@mui/material";

interface OrderItem {
    productId: number;
    productName: string;
    quantity: number;
    price: number;
}

interface OrderUser {
    id: number;
    username: string;
    email: string;
    fullName?: string;
}

interface Order {
    id: number;
    status: "PENDING" | "PAID" | "FAILED" | "CANCELLED";
    totalPrice: number;
    user: OrderUser;
    items: OrderItem[];
}

const ORDER_STATUS_OPTIONS: Array<Order["status"]> = [
    "PENDING",
    "PAID",
    "FAILED",
    "CANCELLED",
];

export default function AdminOrdersPage() {
    const [orders, setOrders] = useState<Order[]>([]);
    const [loading, setLoading] = useState(false);
    // trạng thái chọn tạm cho từng orderId
    const [tempStatus, setTempStatus] = useState<Record<number, Order["status"]>>(
        {}
    );

    const loadOrders = async () => {
        setLoading(true);
        try {
            // ✅ khớp AdminOrderController: GET /api/admin/orders
            const res = await api.get("/admin/orders");
            const data: Order[] = res.data;
            setOrders(data);
            // đồng bộ trạng thái tạm theo dữ liệu mới
            const next: Record<number, Order["status"]> = {};
            data.forEach((o) => (next[o.id] = o.status));
            setTempStatus(next);
        } catch (err: any) {
            alert(err.response?.data?.error || "Lỗi tải đơn hàng");
        } finally {
            setLoading(false);
        }
    };

    const handleSelectChange = (orderId: number, value: string) => {
        // ép kiểu an toàn theo enum
        const v = (value as Order["status"]) || "PENDING";
        setTempStatus((s) => ({ ...s, [orderId]: v }));
    };

    const handleUpdateStatus = async (orderId: number) => {
        const status = tempStatus[orderId];
        if (!status) return;

        try {
            // ✅ khớp AdminOrderController: PUT /api/admin/orders/{id}/status?status=PAID
            await api.put(`/admin/orders/${orderId}/status`, null, {
                params: { status },
            });
            await loadOrders();
        } catch (err: any) {
            alert(err.response?.data?.error || "Cập nhật trạng thái thất bại");
        }
    };

    useEffect(() => {
        loadOrders();
    }, []);

    return (
        <Box sx={{ p: 3 }}>
            <Stack direction="row" alignItems="center" justifyContent="space-between">
                <Typography variant="h4" gutterBottom>
                    📦 Quản lý đơn hàng
                </Typography>
                <Button onClick={loadOrders} variant="outlined">
                    Refresh
                </Button>
            </Stack>

            {loading ? (
                <Box sx={{ mt: 4, display: "flex", gap: 1, alignItems: "center" }}>
                    <CircularProgress size={20} /> <span>Đang tải...</span>
                </Box>
            ) : (
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>Mã đơn</TableCell>
                            <TableCell>Khách hàng</TableCell>
                            <TableCell>Email</TableCell>
                            <TableCell>Tổng tiền</TableCell>
                            <TableCell>Trạng thái</TableCell>
                            <TableCell>Hành động</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {orders.map((order) => {
                            const current = order.status;
                            const selected = tempStatus[order.id] ?? current;
                            const isChanged = selected !== current;

                            return (
                                <TableRow key={order.id}>
                                    <TableCell>{order.id}</TableCell>
                                    <TableCell>
                                        {order.user?.fullName || order.user?.username}
                                    </TableCell>
                                    <TableCell>{order.user?.email}</TableCell>
                                    <TableCell>{order.totalPrice.toLocaleString()} đ</TableCell>
                                    <TableCell>
                                        <Select
                                            size="small"
                                            value={selected}
                                            onChange={(e) =>
                                                handleSelectChange(order.id, e.target.value as string)
                                            }
                                            sx={{ minWidth: 160 }}
                                        >
                                            {ORDER_STATUS_OPTIONS.map((s) => (
                                                <MenuItem key={s} value={s}>
                                                    {s === "PENDING" && "Đang chờ"}
                                                    {s === "PAID" && "Đã thanh toán"}
                                                    {s === "FAILED" && "Thất bại"}
                                                    {s === "CANCELLED" && "Đã hủy"}
                                                </MenuItem>
                                            ))}
                                        </Select>
                                    </TableCell>
                                    <TableCell>
                                        <Button
                                            variant="contained"
                                            disabled={!isChanged}
                                            onClick={() => handleUpdateStatus(order.id)}
                                        >
                                            Lưu
                                        </Button>
                                    </TableCell>
                                </TableRow>
                            );
                        })}
                    </TableBody>
                </Table>
            )}
        </Box>
    );
}
