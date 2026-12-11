package model;

public class DiemSinhVien {
    private final SinhVien sinhVien;
    private double diem;

    public DiemSinhVien(SinhVien sinhVien, double diem) {
        this.sinhVien = sinhVien;
        setDiem(diem);
    }

    public SinhVien getSinhVien() { return sinhVien; }
    public double getDiem() { return diem; }

    public void setDiem(double diem) {
        if (!(diem >= 0 && diem <= 10)) {
            throw new IllegalArgumentException("Điểm phải từ 0 đến 10");
        }
        this.diem = diem;
    }
}