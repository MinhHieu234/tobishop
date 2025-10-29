import React, { useEffect, useState } from "react";
import {
    Box,
    Typography,
    Paper,
    Chip,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    CircularProgress,
    Container,
    Card,
    CardContent,
    Divider,
    Button,
} from "@mui/material";
import { useParams, useNavigate } from "react-router-dom";
import api from "../api/axiosClient";

interface OrderItem {
    product_name: string;
    size?: string;
    quantity: number;
    price: number;
}

interface Customer {
    full_name: string;
    email: string;
    address: string;
}

interface OrderDetail {
    id: number;
    created_at: string;
    status: string;
    total_price: number;
    customer: Customer;
    items: OrderItem[];
}

const formatVND = (n: number) =>
    n.toLocaleString("vi-VN", { style: "currency", currency: "VND" });

export default function OrderDetailPage() {
    const { id } = useParams<{ id: string }>();
    const [order, setOrder] = useState<OrderDetail | null>(null);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    useEffect(() => {
        const fetchOrder = async () => {
            try {
                const res = await api.get(`/orders/${id}`);
                setOrder(res.data);
            } catch (err) {
                console.error("Failed to fetch order detail", err);
            } finally {
                setLoading(false);
            }
        };
        fetchOrder();
    }, [id]);

    if (loading) {
        return (
            <Box sx={{ display: "flex", justifyContent: "center", mt: 8 }}>
                <CircularProgress />
            </Box>
        );
    }

    if (!order) {
        return (
            <Container>
                <Typography variant="h6" color="error" sx={{ mt: 4 }}>
                    ❌ Không tìm thấy hóa đơn.
                </Typography>
            </Container>
        );
    }

    return (
        <Container maxWidth="md" sx={{ mt: 4 }}>
            <Button variant="outlined" onClick={() => navigate(-1)} sx={{ mb: 2 }}>
                ← Quay lại
            </Button>

            <Card sx={{ borderRadius: 3, boxShadow: 3 }}>
                <CardContent>
                    <Typography variant="h5" gutterBottom>
                        🧾 Hóa đơn #{order.id}
                    </Typography>

                    <Box sx={{ mb: 2 }}>
                        <Typography>
                            <b>Ngày tạo:</b>{" "}
                            {new Date(order.created_at).toLocaleString("vi-VN")}
                        </Typography>
                        <Typography>
                            <b>Khách hàng:</b> {order.customer.full_name}
                        </Typography>
                        <Typography>
                            <b>Email:</b> {order.customer.email}
                        </Typography>
                        <Typography>
                            <b>Địa chỉ:</b> {order.customer.address}
                        </Typography>
                        <Typography>
                            <b>Trạng thái:</b>{" "}
                            <Chip label={order.status} color="primary" size="small" />
                        </Typography>
                    </Box>

                    <Divider sx={{ my: 2 }} />

                    <Typography variant="h6" gutterBottom>
                        🛍️ Chi tiết sản phẩm
                    </Typography>
                    <TableContainer component={Paper}>
                        <Table>
                            <TableHead>
                                <TableRow sx={{ backgroundColor: "#f5f5f5" }}>
                                    <TableCell><b>Sản phẩm</b></TableCell>
                                    <TableCell><b>Kích thước</b></TableCell>
                                    <TableCell><b>Số lượng</b></TableCell>
                                    <TableCell><b>Giá</b></TableCell>
                                </TableRow>
                            </TableHead>
                            <TableBody>
                                {order.items.map((item, index) => (
                                    <TableRow key={index}>
                                        <TableCell>{item.product_name}</TableCell>
                                        <TableCell>{item.size ?? "-"}</TableCell>
                                        <TableCell>{item.quantity}</TableCell>
                                        <TableCell>{formatVND(item.price)}</TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </TableContainer>

                    <Box sx={{ mt: 3, textAlign: "right" }}>
                        <Typography variant="h6">
                            Tổng cộng:{" "}
                            <Typography
                                component="span"
                                variant="h6"
                                color="primary"
                                fontWeight="bold"
                            >
                                {formatVND(order.total_price)}
                            </Typography>
                        </Typography>
                    </Box>
                </CardContent>
            </Card>
        </Container>
    );
}
