package view;

import model.TaiKhoan;
import model.VaiTro;
import service.QuanLyTaiKhoan;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.prefs.Preferences;

/**
 * Màn hình đăng nhập (Swing thuần, không dùng thư viện ngoài).
 * Cấu trúc: LoginFrame -> NenGradient (nền) -> TheDangNhap (khung form).
 */
public class LoginFrame extends JFrame {

    // ===== Bảng màu & Font dùng chung (tối ưu tránh cấp phát lặp lại) =====
    private static final Color NAVY = Color.decode("#1E3A8A");
    private static final Color TEAL = Color.decode("#0F4C5C");
    private static final Color XANH_NHAT = Color.decode("#93C5FD");
    private static final Color XANH_NUT = Color.decode("#2563EB");
    private static final Color XANH_NUT_HOVER = Color.decode("#1D4ED8");
    private static final Color MAU_CHU_NHAP = Color.decode("#0F172A");
    private static final Color MAU_GOI_Y = new Color(148, 163, 184);
    private static final Color MAU_MAT = new Color(100, 116, 139);
    private static final Color MAU_THE = new Color(0x24, 0x43, 0x7A, 235);
    private static final Color MAU_VIEN_THE = new Color(147, 197, 253, 160);
    private static final Color MAU_DUONG_KE = new Color(147, 197, 253, 110);
    private static final Color MAU_FOOTER = new Color(255, 255, 255, 150);

    private static final Font FONT_12_PLAIN = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_13_PLAIN = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_14_PLAIN = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_15_BOLD = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_16_BOLD = new Font("Segoe UI", Font.BOLD, 16);

    private static final String DUONG_DAN_LOGO_CHINH = "D:\\Tai lieu htap\\LOGO_DHXD_1.png";
    private static final String[] DUONG_DAN_LOGO_FALLBACK = {
            "resources/images/logo_huce.png",
            "src/main/resources/images/logo_huce.png",
            "images/logo_huce.png"
    };

    private final Preferences luuTru = Preferences.userNodeForPackage(LoginFrame.class);

    private final HintTextField txtTen = new HintTextField("Nhập tên đăng nhập hoặc mã cán bộ");
    private final JPasswordField txtMatKhau = new JPasswordField();
    private final JCheckBox chkNho = new JCheckBox("Ghi nhớ đăng nhập");
    private final NutBoGoc btnDangNhap = new NutBoGoc("ĐĂNG NHẬP");

    public LoginFrame() {
        super("Đăng nhập - Quản lý điểm thi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        NenGradient nen = new NenGradient();
        JPanel giua = new JPanel(new GridBagLayout());
        giua.setOpaque(false);
        giua.add(taoTheDangNhap());
        nen.add(giua, BorderLayout.CENTER);
        nen.add(taoFooter(), BorderLayout.SOUTH);
        setContentPane(nen);

        // Xóa giá trị cũ (như "daotao") để lần mở form luôn trống
        if ("daotao".equalsIgnoreCase(luuTru.get("tenDangNhap", "").trim())) {
            luuTru.remove("tenDangNhap");
        }
        txtTen.setText("");
        chkNho.setSelected(false);

        getRootPane().setDefaultButton(btnDangNhap);
        btnDangNhap.addActionListener(e -> dangNhap());

        // Phím ESC thoát nhanh chương trình
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "thoat");
        getRootPane().getActionMap().put("thoat", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    // ================= XÂY DỰNG GIAO DIỆN =================

    private JPanel taoTheDangNhap() {
        TheDangNhap the = new TheDangNhap();
        the.setLayout(new BoxLayout(the, BoxLayout.Y_AXIS));
        the.setBorder(new EmptyBorder(26, 32, 24, 32));
        the.setPreferredSize(new Dimension(440, 510));

        the.add(full(new LogoXayDung()));
        the.add(Box.createVerticalStrut(10));
        the.add(nhan("TRƯỜNG ĐẠI HỌC XÂY DỰNG HÀ NỘI", FONT_12_PLAIN, Color.WHITE, SwingConstants.CENTER));
        the.add(Box.createVerticalStrut(4));
        the.add(nhan("HỆ THỐNG QUẢN LÝ ĐIỂM THI", FONT_15_BOLD, Color.WHITE, SwingConstants.CENTER));
        the.add(Box.createVerticalStrut(12));
        the.add(full(new DuongKe()));
        the.add(Box.createVerticalStrut(16));

        the.add(nhan("ĐĂNG NHẬP HỆ THỐNG", FONT_16_BOLD, Color.WHITE, SwingConstants.LEFT));
        the.add(Box.createVerticalStrut(14));

        the.add(nhan("Tên đăng nhập / Mã cán bộ", FONT_13_PLAIN, Color.WHITE, SwingConstants.LEFT));
        the.add(Box.createVerticalStrut(5));
        the.add(oNhap(txtTen, null));
        the.add(Box.createVerticalStrut(12));

        the.add(nhan("Mật khẩu", FONT_13_PLAIN, Color.WHITE, SwingConstants.LEFT));
        the.add(Box.createVerticalStrut(5));
        NutMat nutMat = new NutMat();
        char kyTuAn = txtMatKhau.getEchoChar();
        nutMat.addActionListener(e -> {
            nutMat.doiTrangThai();
            txtMatKhau.setEchoChar(nutMat.dangHien() ? (char) 0 : kyTuAn);
        });
        the.add(oNhap(txtMatKhau, nutMat));
        the.add(Box.createVerticalStrut(16));

        btnDangNhap.setPreferredSize(new Dimension(100, 46));
        the.add(full(btnDangNhap));
        the.add(Box.createVerticalStrut(12));

        chkNho.setOpaque(false);
        chkNho.setForeground(Color.WHITE);
        chkNho.setFocusPainted(false);
        chkNho.setFont(FONT_13_PLAIN);

        JLabel quen = new JLabel("Quên mật khẩu?");
        quen.setFont(FONT_13_PLAIN);
        quen.setForeground(XANH_NHAT);
        quen.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        quen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Vui lòng liên hệ quản trị viên để được cấp lại mật khẩu.");
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                quen.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                quen.setForeground(XANH_NHAT);
            }
        });

        JPanel hang = new JPanel(new BorderLayout());
        hang.setOpaque(false);
        hang.add(chkNho, BorderLayout.WEST);
        hang.add(quen, BorderLayout.EAST);
        the.add(full(hang));
        return the;
    }

    private JLabel taoFooter() {
        JLabel footer = new JLabel(
                "Hệ thống Quản lý Điểm thi - Ban Giám Hiệu & Tổ CNTT. Phiên bản v4.2.1-backend",
                SwingConstants.CENTER);
        footer.setFont(FONT_12_PLAIN);
        footer.setForeground(MAU_FOOTER);
        footer.setBorder(new EmptyBorder(10, 0, 14, 0));
        return footer;
    }

    private JLabel nhan(String chu, Font font, Color mau, int canh) {
        JLabel l = new JLabel(chu, canh);
        l.setFont(font);
        l.setForeground(mau);
        return full(l);
    }

    private RoundedPanel oNhap(JTextField o, Component phai) {
        RoundedPanel p = new RoundedPanel();
        o.setBorder(null);
        o.setOpaque(false);
        o.setFont(FONT_14_PLAIN);
        o.setForeground(MAU_CHU_NHAP);
        p.add(o, BorderLayout.CENTER);
        if (phai != null) {
            p.add(phai, BorderLayout.EAST);
        }
        p.setPreferredSize(new Dimension(100, 44));
        return full(p);
    }

    private <T extends JComponent> T full(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    // ================= XỬ LÝ ĐĂNG NHẬP =================

    private void dangNhap() {
        String ten = txtTen.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword());

        if (ten.isEmpty() || matKhau.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            TaiKhoan tk = new QuanLyTaiKhoan().dangNhap(ten, matKhau);
            if (tk == null) {
                JOptionPane.showMessageDialog(this, "Sai tên đăng nhập, mật khẩu hoặc tài khoản bị khóa.",
                        "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
                txtMatKhau.setText("");
                return;
            }
            if (chkNho.isSelected()) {
                luuTru.put("tenDangNhap", ten);
            } else {
                luuTru.remove("tenDangNhap");
            }
            JOptionPane.showMessageDialog(this,
                    "Đăng nhập thành công!\nXin chào " + tk.getTenDangNhap() + " (" + tk.getVaiTro() + ")");

            if (tk.getVaiTro() == VaiTro.DAO_TAO) {
                JFrame chinh = new JFrame("Quản lý điểm thi");
                chinh.setContentPane(new BangDiemPanel());
                chinh.setDefaultCloseOperation(EXIT_ON_CLOSE);
                chinh.setExtendedState(JFrame.MAXIMIZED_BOTH);
                chinh.setVisible(true);
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không kết nối được CSDL:\n" + ex.getMessage(),
                    "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= CÁC THÀNH PHẦN TỰ VẼ =================

    private static class NenGradient extends JPanel {
        NenGradient() {
            super(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), getHeight(), TEAL));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static class TheDangNhap extends JPanel {
        TheDangNhap() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(MAU_THE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 28, 28));
            g2.setColor(MAU_VIEN_THE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 28, 28));
            g2.dispose();
        }
    }

    /**
     * Hiển thị trực tiếp file ảnh logo của Trường Đại học Xây dựng Hà Nội.
     * Cache ảnh đã scale theo kích thước khung để vẽ nhanh và sắc nét.
     */
    private static class LogoXayDung extends JComponent {
        private final BufferedImage anhGoc;

        LogoXayDung() {
            setPreferredSize(new Dimension(80, 80));
            this.anhGoc = taiAnhLogo();
        }

        private BufferedImage taiAnhLogo() {
            File fileChinh = new File(DUONG_DAN_LOGO_CHINH);
            if (fileChinh.exists() && fileChinh.isFile()) {
                try {
                    return ImageIO.read(fileChinh);
                } catch (Exception ignored) {
                }
            }
            try (InputStream is = getClass().getResourceAsStream("/images/logo_huce.png")) {
                if (is != null) {
                    return ImageIO.read(is);
                }
            } catch (Exception ignored) {
            }
            for (String path : DUONG_DAN_LOGO_FALLBACK) {
                File f = new File(path);
                if (f.exists() && f.isFile()) {
                    try {
                        return ImageIO.read(f);
                    } catch (Exception ignored) {
                    }
                }
            }
            return null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);

            int size = Math.min(getWidth(), getHeight()) - 4;
            size = Math.max(24, Math.min(size, 76));
            int x0 = (getWidth() - size) / 2;
            int y0 = (getHeight() - size) / 2;

            RoundRectangle2D khung = new RoundRectangle2D.Double(x0, y0, size, size, 12, 12);
            g2.setColor(Color.WHITE);
            g2.fill(khung);

            if (anhGoc != null && anhGoc.getWidth() > 0 && anhGoc.getHeight() > 0) {
                int pad = 3;
                int box = Math.max(1, size - pad * 2);
                double scale = Math.min((double) box / anhGoc.getWidth(), (double) box / anhGoc.getHeight());
                int drawW = Math.max(1, (int) Math.round(anhGoc.getWidth() * scale));
                int drawH = Math.max(1, (int) Math.round(anhGoc.getHeight() * scale));
                int dx = x0 + (size - drawW) / 2;
                int dy = y0 + (size - drawH) / 2;
                g2.drawImage(anhGoc, dx, dy, drawW, drawH, null);
            } else {
                g2.setColor(NAVY);
                g2.setFont(FONT_12_PLAIN);
                FontMetrics fm = g2.getFontMetrics();
                String txt = "HUCE";
                g2.drawString(txt, x0 + (size - fm.stringWidth(txt)) / 2f,
                        y0 + (size + fm.getAscent() - fm.getDescent()) / 2f);
            }

            g2.dispose();
        }
    }

    private static class DuongKe extends JComponent {
        DuongKe() {
            setPreferredSize(new Dimension(100, 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(MAU_DUONG_KE);
            g.fillRect(0, 0, getWidth(), 1);
        }
    }

    private static class RoundedPanel extends JPanel {
        RoundedPanel() {
            super(new BorderLayout(4, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(2, 12, 2, 6));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
            g2.dispose();
        }
    }

    private static class HintTextField extends JTextField {
        private final String goiY;

        HintTextField(String goiY) {
            this.goiY = goiY;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(MAU_GOI_Y);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(goiY, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    }

    private static class NutMat extends JButton {
        private boolean hien = false;

        NutMat() {
            setPreferredSize(new Dimension(36, 36));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Hiện / ẩn mật khẩu");
        }

        boolean dangHien() {
            return hien;
        }

        void doiTrangThai() {
            hien = !hien;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(MAU_MAT);
            g2.setStroke(new BasicStroke(1.8f));
            double x = getWidth() / 2.0, y = getHeight() / 2.0;
            g2.draw(new Ellipse2D.Double(x - 10, y - 6, 20, 12));
            if (hien) {
                g2.fill(new Ellipse2D.Double(x - 3, y - 3, 6, 6));
            } else {
                g2.draw(new Line2D.Double(x - 9, y + 7, x + 9, y - 7));
            }
            g2.dispose();
        }
    }

    private static class NutBoGoc extends JButton {
        private boolean hover = false;

        NutBoGoc(String chu) {
            super(chu);
            setFont(FONT_15_BOLD);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? XANH_NUT_HOVER : XANH_NUT);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}