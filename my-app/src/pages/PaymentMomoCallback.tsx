import { useEffect, useState } from "react";
import { Box, Typography, CircularProgress, Button, Alert } from "@mui/material";
import api from "../api/axiosClient";

export default function PaymentMomoCallback() {
    const [message, setMessage] = useState("⏳ Đang xác nhận thanh toán...");
    const [status, setStatus] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        let retryCount = 0;
        const maxRetries = 5; // 🔁 kiểm tra tối đa 5 lần
        const retryDelay = 2000; // ⏱ mỗi lần cách nhau 2 giây

        const checkPaymentStatus = async () => {
            try {
                // 🔹 Lấy orderId từ URL (MoMo luôn trả về qua query param)
                const params = new URLSearchParams(window.location.search);
                const orderIdFromUrl = params.get("orderId");
                const savedOrderId = localStorage.getItem("lastOrderId");

                // ✅ Ưu tiên orderId trong URL vì đó là mã MoMo thực
                const finalOrderId = orderIdFromUrl || savedOrderId;

                if (!finalOrderId) {
                    setMessage("❌ Không tìm thấy mã đơn hàng để xác nhận!");
                    setLoading(false);
                    return;
                }

                console.log("🔍 Kiểm tra đơn hàng MoMo:", finalOrderId);

                // 🔹 Gọi API backend (phải trùng với định dạng lưu trong DB)
                const res = await api.get(`/public/orders/momo/${finalOrderId}/status`);
                const orderStatus = res.data.status;
                setStatus(orderStatus);

                // ✅ Hiển thị thông báo theo trạng thái
                switch (orderStatus) {
                    case "PAID":
                        setMessage("✅ Thanh toán MoMo thành công!");
                        setLoading(false);
                        return;
                    case "FAILED":
                        setMessage("❌ Thanh toán thất bại hoặc bị hủy!");
                        setLoading(false);
                        return;
                    case "PENDING":
                        setMessage("⚠️ Đơn hàng đang chờ xác nhận từ MoMo...");
                        break;
                    default:
                        setMessage(`⚠️ Trạng thái đơn hàng: ${orderStatus}`);
                }

                // 🔁 Nếu vẫn PENDING thì thử lại
                if (retryCount < maxRetries) {
                    retryCount++;
                    console.log(`⏳ Lần kiểm tra #${retryCount}...`);
                    setTimeout(checkPaymentStatus, retryDelay);
                } else {
                    setMessage("⚠️ Chưa có phản hồi từ MoMo. Vui lòng kiểm tra lại sau ít phút.");
                    setLoading(false);
                }
            } catch (err: any) {
                console.error("❌ Lỗi khi kiểm tra trạng thái đơn hàng:", err);

                if (retryCount < maxRetries) {
                    retryCount++;
                    setTimeout(checkPaymentStatus, retryDelay);
                } else {
                    setMessage("⚠️ Lỗi khi kiểm tra trạng thái đơn hàng! (Kiểm tra lại server hoặc orderId)");
                    setLoading(false);
                }
            }
        };

        checkPaymentStatus();
    }, []);

    return (
        <Box sx={{ textAlign: "center", mt: 10 }}>
            {loading ? (
                <>
                    <CircularProgress />
                    <Typography variant="h6" sx={{ mt: 3 }}>
                        {message}
                    </Typography>
                </>
            ) : (
                <>
                    <Typography variant="h5" sx={{ mt: 3 }}>
                        {message}
                    </Typography>

                    {status === "FAILED" && (
                        <Alert severity="error" sx={{ mt: 2, display: "inline-flex" }}>
                            Giao dịch không thành công. Vui lòng thử lại hoặc chọn phương thức khác.
                        </Alert>
                    )}

                    {status === "PENDING" && (
                        <Alert severity="warning" sx={{ mt: 2, display: "inline-flex" }}>
                            Hệ thống đang chờ xác nhận thanh toán từ MoMo. Vui lòng kiểm tra lại sau ít phút.
                        </Alert>
                    )}

                    <Button
                        variant="contained"
                        sx={{ mt: 4 }}
                        color="primary"
                        onClick={() => (window.location.href = "/orders")}
                    >
                        Xem lịch sử đơn hàng
                    </Button>
                </>
            )}
        </Box>
    );
}
