package app;
import com.formdev.flatlaf.FlatLightLaf;
import service.QuanLyTaiKhoan;
import model.*;
import view.BangDiemPanel;
import javax.swing.*;
public class Main {
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            FlatLightLaf.setup();
            UIManager.put("Button.arc",16);
            JTextField ten=new JTextField(); JPasswordField mk=new JPasswordField();
            try {
                QuanLyTaiKhoan ql=new QuanLyTaiKhoan();
                TaiKhoan tk=null;
                while(tk==null){
                    if(JOptionPane.showConfirmDialog(null,new Object[]{"Tên đăng nhập",ten,"Mật khẩu",mk},"Đăng nhập",JOptionPane.OK_CANCEL_OPTION)!=0) return;
                    tk=ql.dangNhap(ten.getText().trim(), new String(mk.getPassword()));
                    if(tk==null) JOptionPane.showMessageDialog(null,"Sai thông tin hoặc tài khoản bị khóa");
                }
                if(tk.getVaiTro()!=VaiTro.DAO_TAO){
                    JOptionPane.showMessageDialog(null,"Màn hình quản lý tài khoản chưa được làm"); return;
                }
                JFrame f=new JFrame("Quản lý điểm thi");
                f.setContentPane(new BangDiemPanel());
                f.setSize(900,550); f.setLocationRelativeTo(null);
                f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.setVisible(true);
            } catch(Exception e){ JOptionPane.showMessageDialog(null,e.getMessage()); }
        });
    }
}