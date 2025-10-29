import React, { useState } from "react";
import {
    Box,
    Fab,
    Paper,
    TextField,
    IconButton,
    Typography,
    CircularProgress,
    Zoom,
} from "@mui/material";
import ChatIcon from "@mui/icons-material/Chat";
import CloseIcon from "@mui/icons-material/Close";
import SendIcon from "@mui/icons-material/Send";
import api from "../api/axiosClient";

interface Message {
    sender: "user" | "bot";
    text: string;
}

export default function ChatWidget() {
    const [open, setOpen] = useState(false);
    const [messages, setMessages] = useState<Message[]>([
        {
            sender: "bot",
            text: "👋 Xin chào! Tôi là **TobiBot**, trợ lý thời trang của bạn. Hỏi tôi về sản phẩm, size hoặc khuyến mãi nhé!",
        },
    ]);
    const [input, setInput] = useState("");
    const [loading, setLoading] = useState(false);

    const handleSend = async () => {
        if (!input.trim()) return;

        const newUserMessage: Message = { sender: "user", text: input };
        setMessages((prev) => [...prev, newUserMessage]);
        setInput("");
        setLoading(true);

        try {
            // ✅ Đảm bảo đường dẫn đúng (axios baseURL = http://localhost:8080/api)
            const res = await api.post("/chat", { message: newUserMessage.text });

            const reply = res.data.reply || "Tôi chưa hiểu rõ, bạn có thể nói lại không?";
            setMessages((prev) => [...prev, { sender: "bot", text: reply }]);
        } catch (err) {
            console.error("❌ Lỗi gọi chatbot:", err);
            setMessages((prev) => [
                ...prev,
                { sender: "bot", text: "⚠️ Lỗi kết nối tới máy chủ, vui lòng thử lại sau." },
            ]);
        } finally {
            setLoading(false);
        }
    };

    return (
        <>
            {/* 💬 Floating Chat Button */}
            <Fab
                color="primary"
                onClick={() => setOpen(!open)}
                sx={{
                    position: "fixed",
                    bottom: 24,
                    right: 24,
                    zIndex: 2000,
                    boxShadow: 4,
                }}
            >
                {open ? <CloseIcon /> : <ChatIcon />}
            </Fab>

            {/* 🧩 Chat Panel */}
            <Zoom in={open}>
                <Paper
                    sx={{
                        position: "fixed",
                        bottom: 90,
                        right: 24,
                        width: 320,
                        height: 420,
                        display: "flex",
                        flexDirection: "column",
                        borderRadius: 3,
                        boxShadow: 5,
                        p: 1.5,
                        backgroundColor: "#f9fafb",
                        zIndex: 1999,
                    }}
                >
                    {/* Header */}
                    <Typography
                        variant="subtitle1"
                        sx={{
                            mb: 1,
                            fontWeight: "bold",
                            color: "#1976d2",
                            borderBottom: "1px solid #e2e8f0",
                            pb: 1,
                        }}
                    >
                        👗 TobiBot - Trợ lý thời trang
                    </Typography>

                    {/* Chat messages */}
                    <Box
                        sx={{
                            flex: 1,
                            overflowY: "auto",
                            p: 1,
                            display: "flex",
                            flexDirection: "column",
                            gap: 1,
                            scrollBehavior: "smooth",
                        }}
                    >
                        {messages.map((msg, i) => (
                            <Box
                                key={i}
                                sx={{
                                    alignSelf: msg.sender === "user" ? "flex-end" : "flex-start",
                                    bgcolor: msg.sender === "user" ? "#1976d2" : "#e2e8f0",
                                    color: msg.sender === "user" ? "white" : "black",
                                    p: 1,
                                    borderRadius: 2,
                                    maxWidth: "80%",
                                    whiteSpace: "pre-line",
                                }}
                            >
                                {msg.text}
                            </Box>
                        ))}

                        {loading && (
                            <Typography color="text.secondary" sx={{ fontSize: 13 }}>
                                ⏳ TobiBot đang nhập...
                            </Typography>
                        )}
                    </Box>

                    {/* Input area */}
                    <Box sx={{ display: "flex", mt: 1 }}>
                        <TextField
                            fullWidth
                            placeholder="Nhập tin nhắn..."
                            value={input}
                            onChange={(e) => setInput(e.target.value)}
                            onKeyDown={(e) => {
                                if (e.key === "Enter") {
                                    e.preventDefault();
                                    handleSend();
                                }
                            }}
                            size="small"
                        />
                        <IconButton
                            color="primary"
                            onClick={handleSend}
                            disabled={loading}
                            sx={{ ml: 1 }}
                        >
                            {loading ? <CircularProgress size={20} /> : <SendIcon />}
                        </IconButton>
                    </Box>
                </Paper>
            </Zoom>
        </>
    );
}
