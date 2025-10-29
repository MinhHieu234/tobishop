import { useEffect, useState } from "react";
import { useSelector } from "react-redux";
import { RootState } from "../store/store";
import api from "../api/axiosClient";
import {
    Box,
    Typography,
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    Accordion,
    AccordionSummary,
    AccordionDetails,
} from "@mui/material";
import ExpandMoreIcon from "@mui/icons-material/ExpandMore";

interface OrderItem {
    productId: number;
    productName: string;
    quantity: number;
    price: number;
}

interface Order {
    id: number;
    status: string;
    totalPrice: number;
    items: OrderItem[];
}

export default function OrderHistoryPage() {
    const { userId } = useSelector((state: RootState) => state.auth);
    const [orders, setOrders] = useState<Order[]>([]);

    const loadOrders = async () => {
        if (!userId) return;
        try {
            const res = await api.get(`/orders/user/${userId}`);
            setOrders(res.data);
        } catch (err: any) {
            alert(err.response?.data?.error || "Lỗi tải lịch sử đơn hàng");
        }
    };

    useEffect(() => {
        loadOrders();
    }, [userId]);

    return (
        <Box sx={{ p: 3 }}>
            <Typography variant="h4" gutterBottom>
                📜 Lịch sử đơn hàng
            </Typography>

            {orders.length === 0 ? (
                <Typography>Bạn chưa có đơn hàng nào</Typography>
            ) : (
                orders.map((order) => (
                    <Accordion key={order.id} sx={{ mb: 2 }}>
                        <AccordionSummary expandIcon={<ExpandMoreIcon />}>
                            <Typography>
                                Đơn #{order.id} - {order.status} - Tổng:{" "}
                                {order.totalPrice.toLocaleString()} đ
                            </Typography>
                        </AccordionSummary>
                        <AccordionDetails>
                            <>
                                <Table>
                                    <TableHead>
                                        <TableRow>
                                            <TableCell>Sản phẩm</TableCell>
                                            <TableCell>Số lượng</TableCell>
                                            <TableCell>Giá</TableCell>
                                            <TableCell>Thành tiền</TableCell>
                                        </TableRow>
                                    </TableHead>
                                    <TableBody>
                                        {order.items.map((item) => (
                                            <TableRow key={item.productId}>
                                                <TableCell>{item.productName}</TableCell>
                                                <TableCell>{item.quantity}</TableCell>
                                                <TableCell>
                                                    {item.price.toLocaleString()} đ
                                                </TableCell>
                                                <TableCell>
                                                    {(item.price * item.quantity).toLocaleString()} đ
                                                </TableCell>
                                            </TableRow>
                                        ))}
                                    </TableBody>
                                </Table>

                                <Typography variant="subtitle1" sx={{ mt: 2 }}>
                                    Tổng cộng: {order.totalPrice.toLocaleString()} đ
                                </Typography>
                            </>
                        </AccordionDetails>
                    </Accordion>
                ))
            )}
        </Box>
    );
}
