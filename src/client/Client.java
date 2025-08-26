package client;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.SwingUtilities;

import model.Player;
import view.GamePlayFRM;
import view.LoginFrm;
import view.MainFRM;

public class Client {
    // Địa chỉ server và cổng kết nối
    private static final String HOST = "localhost";
    private static final int PORT = 12345;
    private static Socket socket;

    // Cho phép class khác lấy socket dùng chung
    public static Socket getSocket() {
        return socket;
    }

    public static void main(String[] args) {
        try {
            socket = new Socket(HOST, PORT);
            System.out.println("Connected to " + HOST + ":" + PORT);

            // Tạo luồng đọc dữ liệu từ server
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            // Tạo luồng gửi dữ liệu tới server
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Hiển thị giao diện login
            LoginFrm loginFrm = new LoginFrm();
            loginFrm.setVisible(true);

            MainFRM[] mainFrmRef = new MainFRM[1];
            GamePlayFRM[] gamePlayFrmRef = new GamePlayFRM[1];
            // Luồng riêng để nhận dữ liệu từ server
            new Thread(() -> {
                String line;
                try {
                    while ((line = in.readLine()) != null) {
                        if (line.equals("LOGIN_SUCCESS")) {
                            // Ví dụ: LOGIN_SUCCESS,username,points,status
                            String[] parts = in.readLine().split(",");
                            int id = parts.length > 1 ? Integer.parseInt(parts[0]) : 0;
                            String username = parts.length > 2 ? parts[1] : "";
                            float points = parts.length > 3 ? Float.parseFloat(parts[2]) : 0;
                            String status = parts.length > 4 ? parts[3] : "";
                            Player player = new Player(id, username, points, status);
                            SwingUtilities.invokeLater(() -> {
                                loginFrm.dispose(); // Đóng cửa sổ đăng nhập
                                mainFrmRef[0] = new MainFRM(player);
                                mainFrmRef[0].setVisible(true);
                            });
                        } else if (line.equals("ONLINE_LIST")) {
                            List<Player> players = new ArrayList<>();
                            while ((line = in.readLine()) != null && !line.trim().isEmpty()) {
                                String[] parts = line.split(",");
                                System.out.println(Arrays.toString(parts));
                                if (parts.length >= 4) {
                                    int id = Integer.parseInt(parts[0]);
                                    String username = parts[1];
                                    Float points = Float.parseFloat(parts[2]);
                                    String status = parts[3];
                                    players.add(new Player(id, username, points, status));
                                }
                            }
                            mainFrmRef[0].updateOnlinePlayers(players);
                        } else if (line.equals("LOGIN_FAIL")) {
                            SwingUtilities.invokeLater(() -> {
                                loginFrm.setStatus("Tên đăng nhập hoặc mật khẩu không đúng!");
                            });
                        } else if (line.equals("CHALLENGE")) {
                            String[] opponent = in.readLine().split(",");
                            Player player = new Player(Integer.parseInt(opponent[0]), opponent[1],
                                    Float.parseFloat(opponent[2]), opponent[3]);
                            SwingUtilities.invokeLater(() -> {
                                if (mainFrmRef[0] != null) {
                                    mainFrmRef[0].showChallengeNotify(player);
                                }
                            });

                        } else if (line.equals("CHALLENGE_DECLINED")) {
                            SwingUtilities.invokeLater(() -> {
                                if (mainFrmRef[0] != null) {
                                    mainFrmRef[0].showChallengeDeclinedMessage();
                                }
                            });
                        } else if (line.equals("CHALLENGE_ACCEPTED")) {
                            SwingUtilities.invokeLater(() -> {
                                if (mainFrmRef[0] != null) {
                                    // mainFrmRef[0].showChallengeAcceptedMessage();
                                }
                            });
                        } else if (line.equals("NEW_GAME")) {
                            String[] opponent = in.readLine().split(",");
                            gamePlayFrmRef[0] = new GamePlayFRM(
                                    Integer.parseInt(opponent[0]),
                                    mainFrmRef[0].getCurrentPlayer().getUsername(),
                                    opponent[1],
                                    0,
                                    0);
                            SwingUtilities.invokeLater(() -> {
                                if (mainFrmRef[0] != null) {
                                    mainFrmRef[0].hideAllJOptionPanes();
                                    mainFrmRef[0].setVisible(false);
                                    gamePlayFrmRef[0].setVisible(true);
                                }
                            });
                        } else if (line.equals("CHOOSE_SUCCESS")) {
                            String[] parts = in.readLine().split(",");
                            int result = Integer.parseInt(parts[0]);
                            String opponentChoice = parts[1];
                            SwingUtilities.invokeLater(() -> {
                                if (gamePlayFrmRef[0] != null) {
                                    gamePlayFrmRef[0].showResultDialog(result, opponentChoice);
                                }
                            });
                        } else if (line.equals("END_GAME")) {
                            SwingUtilities.invokeLater(() -> {
                                if (gamePlayFrmRef[0] != null) {
                                    gamePlayFrmRef[0].dispose();
                                    mainFrmRef[0].setVisible(true);
                                }
                            });
                        } else if (line.equals("OPPONENT_END_GAME")) {
                            SwingUtilities.invokeLater(() -> {
                                if (gamePlayFrmRef[0] != null) {
                                    gamePlayFrmRef[0].dispose();
                                    mainFrmRef[0].setVisible(true);
                                    mainFrmRef[0].showOpponentLeftMessage();
                                }
                            });
                        } else if (line.equals("START_GAME")) {
                            SwingUtilities.invokeLater(() -> {
                                if (gamePlayFrmRef[0] != null) {
                                    gamePlayFrmRef[0].startGameAgain();
                                }
                            });
                        } else if (line.equals("WAITING_FOR_OPPONENT")) {
                            SwingUtilities.invokeLater(() -> {
                                if (gamePlayFrmRef[0] != null) {
                                    gamePlayFrmRef[0].showWaitingForOpponentMessage();
                                }
                            });
                        } else {
                            // Các thông báo khác từ server
                            System.out.println("[Server]: " + line);
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Mất kết nối tới server.");
                }
            }).start();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
