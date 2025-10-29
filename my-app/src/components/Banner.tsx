import React from "react";
import { Box, Typography } from "@mui/material";
import Slider from "react-slick";
import "slick-carousel/slick/slick.css";
import "slick-carousel/slick/slick-theme.css";

export default function Banner() {
    const banners = [
        {
            img: "https://bizweb.dktcdn.net/thumb/large/100/080/529/themes/1034664/assets/banner_1.jpg?1758354445595",
            text: "🔥 Bộ sưu tập mới - Phong cách trẻ trung",
        },
        {
            img: "https://badass.vn/wp-content/uploads/2025/07/BANNER-WEB1220X430-e1752808893815.jpg",
            text: "⚡ Giảm giá 50% cho áo khoác nam",
        },
        {
            img: "https://4menshop.com/images/thumbs/news/-602.jpg",
            text: "🎉 Áo phông & quần short - Mix & Match",
        },
    ];

    const settings = {
        dots: true,
        infinite: true,
        autoplay: true,
        autoplaySpeed: 4000,
        speed: 800,
        slidesToShow: 1,
        slidesToScroll: 1,
        arrows: false,
        fade: true,
        pauseOnHover: false,
    };

    return (
        <Box
            sx={{
                width: "100vw",
                position: "relative",
                left: "50%",
                right: "50%",
                ml: "-50vw",
                mr: "-50vw",
                overflow: "hidden",
                mt: 0,
                zIndex: 1,
            }}
        >
            <Slider {...settings}>
                {banners.map((b, i) => (
                    <Box
                        key={i}
                        sx={{
                            position: "relative",
                            overflow: "hidden",
                            height: { xs: "220px", sm: "280px", md: "340px" }, // ✅ tự co chiều cao theo màn hình
                        }}
                    >
                        <img
                            src={b.img}
                            alt={`banner-${i}`}
                            style={{
                                width: "100%",
                                height: "100%",
                                objectFit: "cover",
                                objectPosition: "center top", // ✅ giữ phần đầu người mẫu
                                transition: "transform 3s ease-in-out, filter 2s ease",
                                transform: "scale(1.03)",
                                filter: "brightness(0.95)",
                            }}
                        />

                        <Typography
                            variant="h5"
                            sx={{
                                position: "absolute",
                                bottom: 25,
                                left: 40,
                                backgroundColor: "rgba(0,0,0,0.5)",
                                color: "#fff",
                                px: 3,
                                py: 1,
                                borderRadius: 2,
                                fontWeight: 600,
                                fontSize: { xs: "0.9rem", sm: "1.1rem", md: "1.3rem" },
                                textShadow: "0 2px 6px rgba(0,0,0,0.6)",
                                transform: "translateY(10px)",
                                opacity: 0,
                                animation: "fadeInUp 1s ease forwards",
                            }}
                        >
                            {b.text}
                        </Typography>
                    </Box>
                ))}
            </Slider>

            {/* Hiệu ứng text xuất hiện mượt */}
            <style>
                {`
                @keyframes fadeInUp {
                    from {
                        opacity: 0;
                        transform: translateY(15px);
                    }
                    to {
                        opacity: 1;
                        transform: translateY(0);
                    }
                }
                `}
            </style>
        </Box>
    );
}
