package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class TaiKhoan {
    private final String tenDangNhap;
    private String matKhau;
    private final VaiTro vaiTro;
    private boolean hoatDong = true;

    public TaiKhoan(String tenDangNhap, String matKhau, VaiTro vaiTro) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
    }

    public String getTenDangNhap() { return tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public VaiTro getVaiTro() { return vaiTro; }
    public boolean isHoatDong() { return hoatDong; }

    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public void setHoatDong(boolean hoatDong) { this.hoatDong = hoatDong; }

    // Mã hóa mật khẩu bằng SHA-256, không lưu mật khẩu thật
    public static String maHoa(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean kiemTraMatKhau(String matKhauNhap) {
        return matKhau.equals(maHoa(matKhauNhap));
    }
}
