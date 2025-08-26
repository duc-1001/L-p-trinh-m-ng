package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.PrintWriter;
import java.net.Socket;

public class GamePlayFRM extends JFrame {
    private JLabel opponentLabel, yourLabel, resultLabel, scoreLabel;
    private JButton btnKeo, btnBua, btnBao;
    private Timer countdownTimer;
    private int timeLeft;
    private JLabel timerLabel;
    private String choice;
    private int roomId;
    private float yourScore, opponentScore;
    private JDialog waitingDialog;

    public GamePlayFRM(int roomId, String yourName, String opponentName, float yourScore, float opponentScore) {
        this.roomId = roomId;
        this.yourScore = yourScore;
        this.opponentScore = opponentScore;
        this.choice = "Kéo";

        setTitle("Oản Tù Tì - Đấu với " + opponentName);
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Thông tin người chơi
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        yourLabel = new JLabel("Bạn: " + yourName, SwingConstants.CENTER);
        opponentLabel = new JLabel("Đối thủ: " + opponentName, SwingConstants.CENTER);
        scoreLabel = new JLabel("Tỉ số: " + yourScore + " - " + opponentScore, SwingConstants.CENTER);
        timerLabel = new JLabel("Thời gian còn lại: 15s", SwingConstants.CENTER);
        infoPanel.add(yourLabel);
        infoPanel.add(opponentLabel);
        infoPanel.add(scoreLabel);
        infoPanel.add(timerLabel);

        // Kết quả và lựa chọn
        resultLabel = new JLabel("Chọn kéo, búa hoặc bao!", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 24));

        // Các nút chọn
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 10));

        btnKeo = createButton("/assets/scissors.png", "Kéo");
        btnBua = createButton("/assets/rock.png", "Búa");
        btnBao = createButton("/assets/paper.png", "Bao");

        buttonPanel.add(btnKeo);
        buttonPanel.add(btnBua);
        buttonPanel.add(btnBao);

        // Sự kiện chọn
        ActionListener chooseListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                choice = "";
                if (e.getSource() == btnKeo) {
                    choice = "Kéo";
                    highlightButton(btnKeo);
                } else if (e.getSource() == btnBua) {
                    choice = "Búa";
                    highlightButton(btnBua);
                } else if (e.getSource() == btnBao) {
                    choice = "Bao";
                    highlightButton(btnBao);
                }
                // TODO: Gửi lựa chọn lên server
            }
        };

        btnKeo.addActionListener(chooseListener);
        btnBua.addActionListener(chooseListener);
        btnBao.addActionListener(chooseListener);

        // Layout tổng thể
        setLayout(new BorderLayout(10, 10));
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(infoPanel, BorderLayout.CENTER);
        topPanel.add(new JSeparator(SwingConstants.HORIZONTAL), BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        add(resultLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        this.startCountdown();
        highlightButton(btnKeo);
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                endGame();
            }
        });
    }

    public void startCountdown() {
        timeLeft = 15;
        timerLabel.setText("Thời gian còn lại: " + timeLeft + "s");
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
        countdownTimer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Thời gian còn lại: " + timeLeft + "s");
            if (timeLeft <= 0) {
                countdownTimer.stop();
                try {
                    Socket socket = client.Client.getSocket();
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println("CHOOSE\n" + roomId + "," + choice);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    javax.swing.JOptionPane.showMessageDialog(this,
                            "Không thể gửi phản hồi tới server!",
                            "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        countdownTimer.start();
    }

    // Hàm tạo JButton với icon resize
    private JButton createButton(String path, String tooltip) {
        ImageIcon icon = new ImageIcon(getClass().getResource(path));
        // resize icon
        Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
        icon = new ImageIcon(img);

        JButton btn = new JButton(icon);
        btn.setToolTipText(tooltip);
        btn.setPreferredSize(new Dimension(70, 70));
        return btn;
    }

    // Hàm cập nhật kết quả (gọi khi nhận kết quả từ server)
    public void showResultDialog(int result, String opponentChoice) {
        String message;
        if (result == 1) {
            yourScore++;
            message = "Bạn thắng!";
        } else if (result == -1) {
            opponentScore++;
            message = "Bạn thua!";
        } else {
            yourScore += 0.5;
            opponentScore += 0.5;
            message = "Hòa!";
        }
        scoreLabel.setText("Tỉ số: " + yourScore + " - " + opponentScore);
        int option = JOptionPane.showOptionDialog(
                this,
                message +
                        "\nĐối thủ chọn: " + opponentChoice +
                        "\nBạn muốn tiếp tục chơi hay thoát game?",
                "Kết quả",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new Object[] { "Tiếp tục", "Thoát game" },
                "Tiếp tục");

        if (option == JOptionPane.YES_OPTION) {
            try {
                Socket socket = client.Client.getSocket();
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                out.println("CONTINUE_GAME\n" + roomId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (option == JOptionPane.NO_OPTION || option == JOptionPane.CLOSED_OPTION) {
            endGame();
        }
    }

    private void endGame() {
        try {
            Socket socket = client.Client.getSocket();
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            out.println("END_GAME\n" + roomId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startGameAgain() {
        if (waitingDialog != null && waitingDialog.isShowing()) {
            waitingDialog.dispose(); // đóng thông báo chờ
            waitingDialog = null;
        }
        choice = "Kéo";
        startCountdown(); // bắt đầu lại đếm ngược
        resultLabel.setText("Chọn kéo, búa hoặc bao!");
        highlightButton(btnKeo);
    }

    public void showWaitingForOpponentMessage() {
        waitingDialog = new JDialog(this, "Thông báo", true);
        waitingDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        JLabel label = new JLabel("Đang chờ đối thủ tham gia...");
        label.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        waitingDialog.add(label);

        waitingDialog.pack();
        waitingDialog.setLocationRelativeTo(this);
        waitingDialog.setVisible(true);
    }

    private void highlightButton(JButton selectedBtn) {
        // Reset về mặc định
        btnKeo.setBackground(null);
        btnBua.setBackground(null);
        btnBao.setBackground(null);

        // Làm nổi bật nút được chọn
        selectedBtn.setBackground(Color.CYAN);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GamePlayFRM(1, "Bạn", "Đối thủ", 0, 0).setVisible(true));
    }
}
