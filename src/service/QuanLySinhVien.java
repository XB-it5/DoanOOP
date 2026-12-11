package service;

import model.*;
import java.util.*;
import static database.DatabaseConnection.*;

public class QuanLySinhVien {
    private final List<SinhVien> dsSinhVien = new ArrayList<>();
    private final List<Lop> dsLop;

    public QuanLySinhVien() {
        dsLop = query("SELECT * FROM lop", r -> new Lop(
                r.getString("maLop"),
                r.getString("tenLop"),
                r.getString("tenKhoa"),
                r.getInt("khoaHoc")));
        taiDuLieu();
    }

    // Đọc lại toàn bộ sinh viên từ CSDL
    private void taiDuLieu() {
        dsSinhVien.clear();
        dsSinhVien.addAll(query("SELECT * FROM sinhvien", r -> new SinhVien(
                r.getString("maSV"),
                r.getString("hoTen"),
                r.getDate("ngaySinh").toLocalDate(),
                r.getString("queQuan"),
                GioiTinh.valueOf(r.getString("gioiTinh")),
                r.getInt("khoaHoc"),
                timLop(r.getString("maLop")))));
    }

    private Lop timLop(String maLop) {
        for (Lop l : dsLop) {
            if (l.getMaLop().equals(maLop)) {
                return l;
            }
        }
        throw new IllegalStateException("Không tìm thấy lớp " + maLop);
    }

    public List<Lop> getDsLop() {
        return dsLop;
    }

    public List<SinhVien> getDsSinhVien() {
        return dsSinhVien;
    }

    public SinhVien timKiem(String maSV) {
        for (SinhVien s : dsSinhVien) {
            if (s.getMaSV().equals(maSV)) {
                return s;
            }
        }
        return null;
    }

    public List<SinhVien> timTheoLop(Lop lop) {
        List<SinhVien> ketQua = new ArrayList<>();
        for (SinhVien s : dsSinhVien) {
            if (s.getLop().getMaLop().equals(lop.getMaLop())) {
                ketQua.add(s);
            }
        }
        return ketQua;
    }

    public void them(SinhVien s) {
        update("INSERT INTO sinhvien VALUES(?,?,?,?,?,?,?)",
                s.getMaSV(), s.getHoTen(), s.getNgaySinh(), s.getQueQuan(),
                s.getGioiTinh().name(), s.getKhoaHoc(), s.getLop().getMaLop());
        taiDuLieu();
    }

    public void sua(SinhVien s) {
        update("UPDATE sinhvien SET hoTen=?, ngaySinh=?, queQuan=?, gioiTinh=?, khoaHoc=?, maLop=? WHERE maSV=?",
                s.getHoTen(), s.getNgaySinh(), s.getQueQuan(), s.getGioiTinh().name(),
                s.getKhoaHoc(), s.getLop().getMaLop(), s.getMaSV());
        taiDuLieu();
    }

    public void xoa(String maSV) {
        update("DELETE FROM sinhvien WHERE maSV=?", maSV);
        taiDuLieu();
    }
}