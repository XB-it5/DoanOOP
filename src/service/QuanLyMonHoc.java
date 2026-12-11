package service;

import model.*;
import java.util.*;
import static database.DatabaseConnection.*;

public class QuanLyMonHoc {
    private final List<MonHoc> dsMonHoc = new ArrayList<>();

    public QuanLyMonHoc() {
        taiDuLieu();
    }

    // Đọc lại toàn bộ môn học từ CSDL
    private void taiDuLieu() {
        dsMonHoc.clear();
        Map<MonHoc, String> maTienQuyet = new HashMap<>();

        query("SELECT * FROM monhoc", r -> {
            MonHoc m = new MonHoc(r.getString("maMon"),
                    r.getString("tenMon"),
                    r.getInt("soTinChi"),
                    LoaiMon.valueOf(r.getString("loaiMon")),
                    null);
            dsMonHoc.add(m);
            maTienQuyet.put(m, r.getString("monTienQuyet"));
            return m;
        });

        // Đọc xong hết mới gắn môn tiên quyết
        for (MonHoc m : maTienQuyet.keySet()) {
            m.setMonTienQuyet(timKiem(maTienQuyet.get(m)));
        }
    }

    public List<MonHoc> getDsMonHoc() {
        return dsMonHoc;
    }

    public MonHoc timKiem(String maMon) {
        for (MonHoc m : dsMonHoc) {
            if (m.getMaMon().equals(maMon)) {
                return m;
            }
        }
        return null;
    }

    private String layMaTienQuyet(MonHoc m) {
        if (m.getMonTienQuyet() == null) {
            return null;
        }
        return m.getMonTienQuyet().getMaMon();
    }

    public void them(MonHoc m) {
        update("INSERT INTO monhoc VALUES(?,?,?,?,?)",
                m.getMaMon(), m.getTenMon(), m.getSoTinChi(),
                m.getLoaiMon().name(), layMaTienQuyet(m));
        taiDuLieu();
    }

    public void sua(MonHoc m) {
        update("UPDATE monhoc SET tenMon=?, soTinChi=?, loaiMon=?, monTienQuyet=? WHERE maMon=?",
                m.getTenMon(), m.getSoTinChi(), m.getLoaiMon().name(),
                layMaTienQuyet(m), m.getMaMon());
        taiDuLieu();
    }

    public void xoa(String maMon) {
        update("DELETE FROM monhoc WHERE maMon=?", maMon);
        taiDuLieu();
    }
}
