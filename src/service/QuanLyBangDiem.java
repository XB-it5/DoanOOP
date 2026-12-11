package service;

import model.*;
import java.util.*;
import static database.DatabaseConnection.*;

public class QuanLyBangDiem {
    private final List<BangDiem> dsBangDiem = new ArrayList<>();

    public QuanLyBangDiem(QuanLyMonHoc qlMon, QuanLySinhVien qlSV) {
        // Đọc các bảng điểm
        dsBangDiem.addAll(query("SELECT * FROM bangdiem", r ->
                new BangDiem(r.getString("maBangDiem"),
                        qlMon.timKiem(r.getString("maMon")),
                        timLop(qlSV, r.getString("maLop")),
                        r.getInt("hocKy"),
                        r.getString("namHoc"))));

        // Đọc điểm sinh viên của từng bảng điểm
        for (BangDiem b : dsBangDiem) {
            query("SELECT * FROM diemsinhvien WHERE maBangDiem=?",
                    r -> b.getDsDiem().add(new DiemSinhVien(
                            qlSV.timKiem(r.getString("maSV")), r.getDouble("diem"))),
                    b.getMaBangDiem());
        }
    }

    private Lop timLop(QuanLySinhVien qlSV, String maLop) {
        for (Lop l : qlSV.getDsLop()) {
            if (l.getMaLop().equals(maLop)) {
                return l;
            }
        }
        throw new IllegalStateException("Không tìm thấy lớp " + maLop);
    }

    public List<BangDiem> getDsBangDiem() {
        return dsBangDiem;
    }

    public BangDiem timBangDiem(Lop lop, MonHoc mon, int hocKy, String namHoc) {
        for (BangDiem b : dsBangDiem) {
            if (b.getLop().getMaLop().equals(lop.getMaLop())
                    && b.getMonHoc().getMaMon().equals(mon.getMaMon())
                    && b.getHocKy() == hocKy
                    && b.getNamHoc().equals(namHoc)) {
                return b;
            }
        }
        return null;
    }

    public BangDiem taoBangDiem(Lop lop, MonHoc mon, int hocKy, String namHoc) {
        BangDiem b = new BangDiem(UUID.randomUUID().toString(), mon, lop, hocKy, namHoc);
        update("INSERT INTO bangdiem VALUES(?,?,?,?,?)",
                b.getMaBangDiem(), mon.getMaMon(), lop.getMaLop(), hocKy, namHoc);
        dsBangDiem.add(b);
        return b;
    }

    public void luuDiem(BangDiem b, SinhVien sv, double diem) {
        if (b.timDiem(sv) == null) {
            b.themDiem(sv, diem);
        } else {
            b.suaDiem(sv, diem);
        }
        update("REPLACE INTO diemsinhvien VALUES(?,?,?)",
                b.getMaBangDiem(), sv.getMaSV(), diem);
    }

    public List<BangDiem> timBangDiemTheoSV(SinhVien sv) {
        List<BangDiem> ketQua = new ArrayList<>();
        for (BangDiem b : dsBangDiem) {
            if (b.timDiem(sv) != null) {
                ketQua.add(b);
            }
        }
        return ketQua;
    }

    public void xoaBangDiem(String maBangDiem) {
        update("DELETE FROM bangdiem WHERE maBangDiem=?", maBangDiem);
        dsBangDiem.removeIf(b -> b.getMaBangDiem().equals(maBangDiem));
    }

    public double tinhDiemTBHocKy(SinhVien sv, int hocKy, String namHoc) {
        List<BangDiem> ds = new ArrayList<>();
        for (BangDiem b : timBangDiemTheoSV(sv)) {
            if (b.getHocKy() == hocKy && b.getNamHoc().equals(namHoc)) {
                ds.add(b);
            }
        }
        return trungBinh(sv, ds);
    }

    public double tinhDiemTichLuy(SinhVien sv) {
        return trungBinh(sv, timBangDiemTheoSV(sv));
    }

    // Học lại thì lấy điểm cao nhất. Trả về -1 nếu chưa có điểm
    private double trungBinh(SinhVien sv, List<BangDiem> ds) {
        Map<String, Double> diemCaoNhat = new HashMap<>();
        Map<String, Integer> tinChi = new HashMap<>();
        for (BangDiem b : ds) {
            String maMon = b.getMonHoc().getMaMon();
            diemCaoNhat.merge(maMon, b.timDiem(sv).getDiem(), Math::max);
            tinChi.put(maMon, b.getMonHoc().getSoTinChi());
        }

        double tongDiem = 0;
        int tongTinChi = 0;
        for (String maMon : diemCaoNhat.keySet()) {
            tongDiem += diemCaoNhat.get(maMon) * tinChi.get(maMon);
            tongTinChi += tinChi.get(maMon);
        }
        return tongTinChi == 0 ? -1 : tongDiem / tongTinChi;
    }
}