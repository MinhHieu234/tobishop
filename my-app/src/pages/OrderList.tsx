import React, { useEffect, useState } from "react";
import {
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Paper,
    Typography,
    Chip,
    Button,
    CircularProgress,
    Box,
    Container,
} from "@mui/material";
import { useNavigate } from "react-router-dom";
import api from "../api/axiosClient";

interface Order {
    id: number;
    created_at: string;
    status: string;
    total_price: number;
    customer_name: string;
    email: string;
}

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

export default function OrderList() {
    const [orders, setOrders] = useState<Order[]>([]);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    useEffect(() => {
        const fetchOrders = async () => {
            try {
                const res = await api.get("/orders");
                setOrders(res.data);
            } catch (err) {
                console.error("Failed to fetch orders", err);
            } finally {
                setLoading(false);
            }
        };
        fetchOrders();
    }, []);

    return (
        <Container maxWidth="lg" sx={{ mt: 5 }}>
            <Typography variant="h4" gutterBottom>
                📦 Danh sách hóa đơn
            </Typography>

            {loading ? (
                <Box sx={{ display: "flex", justifyContent: "center", mt: 4 }}>
                    <CircularProgress />
                </Box>
            ) : (
                <TableContainer component={Paper} sx={{ mt: 2, borderRadius: 3 }}>
                    <Table>
                        <TableHead>
                            <TableRow sx={{ backgroundColor: "#1976d214" }}>
                                <TableCell><b>ID</b></TableCell>
                                <TableCell><b>Ngày tạo</b></TableCell>
                                <TableCell><b>Khách hàng</b></TableCell>
                                <TableCell><b>Trạng thái</b></TableCell>
                                <TableCell><b>Tổng tiền</b></TableCell>
                                <TableCell align="center"><b>Chi tiết</b></TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {orders.map((order) => (
                                <TableRow key={order.id}>
                                    <TableCell>{order.id}</TableCell>
                                    <TableCell>
                                        {new Date(order.created_at).toLocaleString("vi-VN")}
                                    </TableCell>
                                    <TableCell>
                                        {order.customer_name}
                                        <Typography variant="body2" color="text.secondary">
                                            {order.email}
                                        </Typography>
                                    </TableCell>
                                    <TableCell>
                                        <Chip
                                            label={order.status}
                                            color={getStatusColor(order.status) as any}
                                        />
                                    </TableCell>
                                    <TableCell>{formatVND(order.total_price)}</TableCell>
                                    <TableCell align="center">
                                        <Button
                                            variant="contained"
                                            size="small"
                                            onClick={() => navigate(`/orders/${order.id}`)}
                                        >
                                            Xem
                                        </Button>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
            )}
        </Container>
    );
}
