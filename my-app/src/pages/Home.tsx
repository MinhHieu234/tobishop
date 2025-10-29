import React from "react";
import { Box } from "@mui/material";
import Banner from "../components/Banner";
import Products from "./Products";
import ChatBot from "../components/ChatBot";

export default function Home() {
    return (
        <Box
            sx={{
                backgroundColor: "#fafafa",
                minHeight: "100vh",
                pt: "90px", // ✅ tạo khoảng trống đúng bằng chiều cao AppBar
                overflowX: "hidden",
            }}
        >
            {/* 🖼️ Banner */}
            <Box
                sx={{
                    width: "100vw",
                    position: "relative",
                    left: "50%",
                    right: "50%",
                    ml: "-50vw",
                    mr: "-50vw",
                    mb: 6,
                }}
            >
                <Banner />
            </Box>

            {/* 🛍️ Sản phẩm */}
            <Products />

            {/* 🤖 Chatbot */}
            <ChatBot />
        </Box>
    );
}
