package model;

public class MonHoc {
    private final String maMon;
    private String tenMon;
    private int soTinChi;
    private LoaiMon loaiMon;
    private MonHoc monTienQuyet;

    public MonHoc(String maMon, String tenMon, int soTinChi,
                  LoaiMon loaiMon, MonHoc monTienQuyet) {
        this.maMon = maMon;
        this.tenMon = tenMon;
        this.soTinChi = soTinChi;
        this.loaiMon = loaiMon;
        this.monTienQuyet = monTienQuyet;
    }

    public String getMaMon() {
        return maMon;
    }

    public String getTenMon() {
        return tenMon;
    }

    public int getSoTinChi() {
        return soTinChi;
    }

    public LoaiMon getLoaiMon() {
        return loaiMon;
    }

    public MonHoc getMonTienQuyet() {
        return monTienQuyet;
    }

    public void setTenMon(String tenMon) {
        this.tenMon = tenMon;
    }

    public void setSoTinChi(int soTinChi) {
        this.soTinChi = soTinChi;
    }

    public void setLoaiMon(LoaiMon loaiMon) {
        this.loaiMon = loaiMon;
    }

    public void setMonTienQuyet(MonHoc monTienQuyet) {
        this.monTienQuyet = monTienQuyet;
    }

    @Override
    public String toString() {
        return maMon + " - " + tenMon;
    }
}