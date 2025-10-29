import { Box, Typography, Stack, Link, Divider } from "@mui/material";
import FacebookIcon from "@mui/icons-material/Facebook";
import InstagramIcon from "@mui/icons-material/Instagram";
import YouTubeIcon from "@mui/icons-material/YouTube";
import LocationOnIcon from "@mui/icons-material/LocationOn";
import EmailIcon from "@mui/icons-material/Email";
import PhoneIcon from "@mui/icons-material/Phone";

export default function Footer() {
    return (
        <Box
            sx={{
                mt: 8,
                backgroundColor: "#000",
                color: "#fff",
                py: 5,
                px: { xs: 3, md: 8 },
                boxShadow: "0 -2px 8px rgba(0,0,0,0.4)",
            }}
        >
            {/* 🏪 Thông tin shop */}
            <Stack
                direction={{ xs: "column", sm: "row" }}
                justifyContent="space-between"
                spacing={4}
                mb={4}
            >
                <Box>
                    <Typography
                        variant="h6"
                        fontWeight="bold"
                        color="#fdd835"
                        gutterBottom
                    >
                        🛍️ Tobi Shop
                    </Typography>
                    <Typography fontSize="0.95rem" color="grey.300">
                        Cửa hàng thời trang hiện đại dành cho giới trẻ.
                        Chúng tôi mang đến những sản phẩm mới nhất, phong cách và chất lượng nhất.
                    </Typography>
                </Box>

                {/* 📍 Liên hệ */}
                <Box>
                    <Typography variant="h6" fontWeight="bold" gutterBottom>
                        Liên hệ
                    </Typography>
                    <Stack spacing={1}>
                        <Stack direction="row" alignItems="center" spacing={1}>
                            <LocationOnIcon fontSize="small" color="warning" />
                            <Typography>268 Lý Thường Kiệt, Quận 10, TP.HCM</Typography>
                        </Stack>
                        <Stack direction="row" alignItems="center" spacing={1}>
                            <EmailIcon fontSize="small" color="warning" />
                            <Typography>support@tobishop.vn</Typography>
                        </Stack>
                        <Stack direction="row" alignItems="center" spacing={1}>
                            <PhoneIcon fontSize="small" color="warning" />
                            <Typography>0123 456 789</Typography>
                        </Stack>
                    </Stack>
                </Box>

                {/* 🌐 Mạng xã hội */}
                <Box>
                    <Typography variant="h6" fontWeight="bold" gutterBottom>
                        Kết nối với chúng tôi
                    </Typography>
                    <Stack direction="row" spacing={2}>
                        <Link href="https://facebook.com" target="_blank" color="inherit">
                            <FacebookIcon fontSize="large" />
                        </Link>
                        <Link href="https://instagram.com" target="_blank" color="inherit">
                            <InstagramIcon fontSize="large" />
                        </Link>
                        <Link href="https://youtube.com" target="_blank" color="inherit">
                            <YouTubeIcon fontSize="large" />
                        </Link>
                    </Stack>
                </Box>
            </Stack>

            <Divider sx={{ borderColor: "rgba(255,255,255,0.2)", mb: 2 }} />

            {/* ⚖️ Bản quyền */}
            <Typography textAlign="center" fontSize="0.9rem" color="grey.400">
                © {new Date().getFullYear()} Tobi Shop — All rights reserved.
            </Typography>
        </Box>
    );
}
