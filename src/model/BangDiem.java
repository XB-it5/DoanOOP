package model;

import java.util.*;

public class BangDiem {
    private final String maBangDiem;
    private final MonHoc monHoc;
    private final Lop lop;
    private final int hocKy;
    private final String namHoc;
    private final List<DiemSinhVien> dsDiem = new ArrayList<>();

    public BangDiem(String maBangDiem, MonHoc monHoc, Lop lop,
                    int hocKy, String namHoc) {
        this.maBangDiem = maBangDiem;
        this.monHoc = monHoc;
        this.lop = lop;
        this.hocKy = hocKy;
        this.namHoc = namHoc;
    }

    public String getMaBangDiem() { return maBangDiem; }
    public MonHoc getMonHoc() { return monHoc; }
    public Lop getLop() { return lop; }
    public int getHocKy() { return hocKy; }
    public String getNamHoc() { return namHoc; }
    public List<DiemSinhVien> getDsDiem() { return dsDiem; }

    // Tìm điểm của một sinh viên, không có thì trả về null
    public DiemSinhVien timDiem(SinhVien sv) {
        for (DiemSinhVien d : dsDiem) {
            if (d.getSinhVien().getMaSV().equals(sv.getMaSV())) {
                return d;
            }
        }
        return null;
    }

    public void themDiem(SinhVien sv, double diem) {
        if (!sv.getLop().getMaLop().equals(lop.getMaLop())) {
            throw new IllegalArgumentException("Sinh viên không thuộc lớp");
        }
        if (timDiem(sv) != null) {
            throw new IllegalArgumentException("Sinh viên đã có điểm");
        }
        dsDiem.add(new DiemSinhVien(sv, diem));
    }

    public void suaDiem(SinhVien sv, double diem) {
        DiemSinhVien d = timDiem(sv);
        if (d == null) {
            throw new IllegalArgumentException("Sinh viên chưa có điểm");
        }
        d.setDiem(diem);
    }

    public void xoaDiem(SinhVien sv) {
        dsDiem.remove(timDiem(sv));
    }
}