package view;

import model.*;
import service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BangDiemPanel extends JPanel {
    private final QuanLySinhVien qlSV = new QuanLySinhVien();
    private final QuanLyMonHoc qlMon = new QuanLyMonHoc();
    private final QuanLyBangDiem qlBD = new QuanLyBangDiem(qlMon, qlSV);

    private final JComboBox<Lop> cbLop =
            new JComboBox<>(qlSV.getDsLop().toArray(new Lop[0]));
    private final JComboBox<MonHoc> cbMon =
            new JComboBox<>(qlMon.getDsMonHoc().toArray(new MonHoc[0]));
    private final JComboBox<Integer> cbKy = new JComboBox<>(new Integer[]{1, 2, 3});
    private final JTextField txtNam = new JTextField("2026-2027", 9);
    private final JTextField txtDiem = new JTextField(5);

    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Mã SV", "Họ tên", "Điểm"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // không cho sửa trực tiếp trên bảng
                }
            };
    private final JTable bang = new JTable(model);

    private BangDiem bangDiem;
    private List<SinhVien> dsSinhVien = List.of();

    public BangDiemPanel() {
        super(new BorderLayout(10, 10));

        JPanel tren = new JPanel();
        tren.add(cbLop);
        tren.add(cbMon);
        tren.add(cbKy);
        tren.add(txtNam);
        tren.add(taoNut("Mở bảng điểm", this::moBangDiem));

        JPanel duoi = new JPanel();
        duoi.add(new JLabel("Điểm:"));
        duoi.add(txtDiem);
        duoi.add(taoNut("Lưu điểm", this::luuDiem));
        duoi.add(taoNut("Điểm TB / tích lũy", this::tinhDiem));

        bang.setRowHeight(28);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
    }

    // Tạo nút, nếu có lỗi thì hiện thông báo
    private JButton taoNut(String ten, Runnable viec) {
        JButton nut = new JButton(ten);
        nut.addActionListener(e -> {
            try {
                viec.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        return nut;
    }

    private void moBangDiem() {
        Lop lop = (Lop) cbLop.getSelectedItem();
        MonHoc mon = (MonHoc) cbMon.getSelectedItem();
        int hocKy = (Integer) cbKy.getSelectedItem();
        String namHoc = txtNam.getText().trim();

        bangDiem = qlBD.timBangDiem(lop, mon, hocKy, namHoc);
        if (bangDiem == null) {
            bangDiem = qlBD.taoBangDiem(lop, mon, hocKy, namHoc);
        }
        dsSinhVien = qlSV.timTheoLop(lop);
        hienThi();
    }

    private void hienThi() {
        model.setRowCount(0);
        for (SinhVien s : dsSinhVien) {
            DiemSinhVien d = bangDiem.timDiem(s);
            model.addRow(new Object[]{
                    s.getMaSV(), s.getHoTen(), d == null ? "" : d.getDiem()});
        }
    }

    private SinhVien sinhVienDangChon() {
        int dong = bang.getSelectedRow();
        if (dong < 0) {
            throw new IllegalStateException("Hãy chọn một sinh viên");
        }
        return dsSinhVien.get(dong);
    }

    private void luuDiem() {
        SinhVien sv = sinhVienDangChon();
        double diem = Double.parseDouble(txtDiem.getText().trim().replace(',', '.'));
        qlBD.luuDiem(bangDiem, sv, diem);
        hienThi();
    }

    private void tinhDiem() {
        SinhVien sv = sinhVienDangChon();
        double tb = qlBD.tinhDiemTBHocKy(sv, bangDiem.getHocKy(), bangDiem.getNamHoc());
        double tichLuy = qlBD.tinhDiemTichLuy(sv);
        JOptionPane.showMessageDialog(this,
                "TB học kỳ: " + dinhDang(tb) + "\nTích lũy: " + dinhDang(tichLuy));
    }

    private String dinhDang(double diem) {
        return diem < 0 ? "chưa có dữ liệu" : String.format("%.2f", diem);
    }
}