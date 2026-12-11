package model;

public class Lop {
    private final String maLop;
    private String tenLop;
    private String tenKhoa;
    private int khoaHoc;

    public Lop(String maLop, String tenLop, String tenKhoa, int khoaHoc) {
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.tenKhoa = tenKhoa;
        this.khoaHoc = khoaHoc;
    }

    public String getMaLop() {
        return maLop;
    }

    public String getTenLop() {
        return tenLop;
    }

    public String getTenKhoa() {
        return tenKhoa;
    }

    public int getKhoaHoc() {
        return khoaHoc;
    }

    public void setTenLop(String tenLop) {
        this.tenLop = tenLop;
    }

    public void setTenKhoa(String tenKhoa) {
        this.tenKhoa = tenKhoa;
    }

    public void setKhoaHoc(int khoaHoc) {
        this.khoaHoc = khoaHoc;
    }

    @Override
    public String toString() {
        return maLop + " - " + tenLop;
    }
}