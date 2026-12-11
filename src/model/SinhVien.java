package model;

import java.time.LocalDate;

public class SinhVien {
    private final String maSV;
    private String hoTen;
    private LocalDate ngaySinh;
    private String queQuan;
    private GioiTinh gioiTinh;
    private int khoaHoc;
    private Lop lop;

    public SinhVien(String maSV, String hoTen, LocalDate ngaySinh, String queQuan,
                    GioiTinh gioiTinh, int khoaHoc, Lop lop) {
        this.maSV = maSV;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.queQuan = queQuan;
        this.gioiTinh = gioiTinh;
        this.khoaHoc = khoaHoc;
        this.lop = lop;
    }

    public String getMaSV() { return maSV; }
    public String getHoTen() { return hoTen; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public String getQueQuan() { return queQuan; }
    public GioiTinh getGioiTinh() { return gioiTinh; }
    public int getKhoaHoc() { return khoaHoc; }
    public Lop getLop() { return lop; }

    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public void setQueQuan(String queQuan) { this.queQuan = queQuan; }
    public void setGioiTinh(GioiTinh gioiTinh) { this.gioiTinh = gioiTinh; }
    public void setKhoaHoc(int khoaHoc) { this.khoaHoc = khoaHoc; }
    public void setLop(Lop lop) { this.lop = lop; }
}