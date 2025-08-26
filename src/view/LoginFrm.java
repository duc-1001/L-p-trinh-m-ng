package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;

    public LoginFrm() {
        setTitle("Đăng nhập tài khoản");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel nền
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(0x2193b0);
                Color color2 = new Color(0x6dd5ed);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bgPanel.setLayout(new BoxLayout(bgPanel, BoxLayout.Y_AXIS));
        bgPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel("ĐĂNG NHẬP GAME");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bgPanel.add(titleLabel);

        bgPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setBorder(BorderFactory.createTitledBorder("Tên đăng nhập"));
        bgPanel.add(usernameField);

        bgPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setBorder(BorderFactory.createTitledBorder("Mật khẩu"));
        bgPanel.add(passwordField);

        bgPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        loginButton = new JButton("Đăng nhập");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setBackground(new Color(0x43cea2));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Hiệu ứng hover
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0x185a9d));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0x43cea2));
            }
        });
        bgPanel.add(loginButton);

        bgPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bgPanel.add(statusLabel);

        setContentPane(bgPanel);

        // Xử lý sự kiện khi nhấn nút đăng nhập
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());
                if (username.isEmpty() || password.isEmpty()) {
                    statusLabel.setText("Vui lòng nhập đủ thông tin!");
                    return;
                }
                statusLabel.setText("Đang kiểm tra...");
                // Gửi thông tin đăng nhập lên server qua socket
                try {
                    java.net.Socket socket = client.Client.getSocket();
                    java.io.PrintWriter out = new java.io.PrintWriter(socket.getOutputStream(), true);
                    out.println("LOGIN\n"+ username + "," + password);
                } catch (Exception ex) {
                    statusLabel.setText("Lỗi kết nối server!");
                }
            }
        });
    }

    public void setStatus(String status) {
        this.statusLabel.setText(status);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrm().setVisible(true);
        });
    }
}
