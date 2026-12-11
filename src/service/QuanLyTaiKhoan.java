package service;

import model.*;
import java.util.*;
import static database.DatabaseConnection.*;

public class QuanLyTaiKhoan {
    private final List<TaiKhoan> dsTaiKhoan = new ArrayList<>();
    private TaiKhoan dangDung; // tài khoản đang đăng nhập

    public QuanLyTaiKhoan() {
        taiDuLieu();
    }

    private void taiDuLieu() {
        dsTaiKhoan.clear();
        dsTaiKhoan.addAll(query("SELECT * FROM taikhoan", r -> {
            TaiKhoan t = new TaiKhoan(r.getString("tenDangNhap"),
                    r.getString("matKhau"),
                    VaiTro.valueOf(r.getString("vaiTro")));
            t.setHoatDong(r.getBoolean("hoatDong"));
            return t;
        }));
    }

    public List<TaiKhoan> getDsTaiKhoan() {
        return dsTaiKhoan;
    }

    public TaiKhoan timKiem(String tenDangNhap) {
        for (TaiKhoan t : dsTaiKhoan) {
            if (t.getTenDangNhap().equals(tenDangNhap)) {
                return t;
            }
        }
        return null;
    }

    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) {
        TaiKhoan t = timKiem(tenDangNhap);
        if (t != null && t.isHoatDong() && t.kiemTraMatKhau(matKhau)) {
            dangDung = t;
            return t;
        }
        return null;
    }

    public void dangXuat() {
        dangDung = null;
    }

    public void them(TaiKhoan t) {
        update("INSERT INTO taikhoan VALUES(?,?,?,?)",
                t.getTenDangNhap(), TaiKhoan.maHoa(t.getMatKhau()),
                t.getVaiTro().name(), true);
        taiDuLieu();
    }

    public void doiMatKhau(String tenDangNhap, String matKhauMoi) {
        update("UPDATE taikhoan SET matKhau=? WHERE tenDangNhap=?",
                TaiKhoan.maHoa(matKhauMoi), tenDangNhap);
        taiDuLieu();
    }

    public void khoa(String tenDangNhap) {
        update("UPDATE taikhoan SET hoatDong=false WHERE tenDangNhap=?", tenDangNhap);
        taiDuLieu();
    }

    public void moKhoa(String tenDangNhap) {
        update("UPDATE taikhoan SET hoatDong=true WHERE tenDangNhap=?", tenDangNhap);
        taiDuLieu();
    }
}