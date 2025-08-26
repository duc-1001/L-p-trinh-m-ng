package server;

import java.io.*;
import java.net.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.*;

import dao.GameRoomDAO;
import dao.UserDAO;
import model.GameRoom;
import model.GameUser;
import model.Player;

// Lớp Server dùng để tạo server lắng nghe client kết nối
public class Server {
    // Cổng server sẽ lắng nghe
    private static final int PORT = 12345;
    // Lưu thông tin tài khoản: username -> password
    private static Map<String, String> accounts = new HashMap<>();
    // Lưu danh sách người chơi đang online: username -> Player
    private static Map<Integer, Player> onlinePlayers = new HashMap<>();
    // Lưu danh sách các luồng gửi dữ liệu tới client
    private static List<PrintWriter> clientOutputs = new ArrayList<>();

    private static Map<Integer, PrintWriter> idToWriter = new HashMap<>();

    private static List<GameRoom> gameRooms = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Server started...");

        // Khởi tạo server socket và lắng nghe kết nối
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                // Chấp nhận kết nối từ client mới
                Socket socket = serverSocket.accept();
                // Tạo luồng xử lý riêng cho mỗi client
                new ClientHandler(socket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Gửi danh sách người chơi online tới tất cả client
    private static synchronized void broadcastOnlinePlayers() {
        StringBuilder sb = new StringBuilder();
        sb.append("ONLINE_LIST\n");
        // Duyệt qua tất cả người chơi online và thêm vào chuỗi gửi đi
        for (Player p : onlinePlayers.values()) {
            sb.append(p.getId()).append(",")
                    .append(p.getUsername()).append(",")
                    .append(p.getPoints()).append(",")
                    .append(p.getStatus()).append("\n");
        }
        String message = sb.toString();
        // Gửi thông tin tới tất cả client
        for (PrintWriter out : clientOutputs) {
            out.print(message);
            out.println();
            out.flush();
        }
    }

    private static Player getPlayerByOutputStream(PrintWriter out) {
        for (Map.Entry<Integer, PrintWriter> entry : idToWriter.entrySet()) {
            if (entry.getValue() == out) {
                return onlinePlayers.get(entry.getKey());
            }
        }
        return null;
    }

    private static GameRoom getGameRoomById(int roomId) {
        for (GameRoom room : gameRooms) {
            if (room.getId() == roomId) {
                return room;
            }
        }
        return null;
    }

    public static int compare(String choice1, String choice2) {
        if (choice1.equals(choice2))
            return 0; // Hòa
        if (choice1.equals("Kéo") && choice2.equals("Bao"))
            return 1; // Kéo thắng Bao
        if (choice1.equals("Búa") && choice2.equals("Kéo"))
            return 1; // Búa thắng Kéo
        if (choice1.equals("Bao") && choice2.equals("Búa"))
            return 1; // Bao thắng Búa
        return -1; // Ngược lại, người 2 thắng
    }

    // Lớp xử lý từng client riêng biệt
    static class ClientHandler extends Thread {
        private Socket socket; // socket kết nối tới client
        private Player player;
        private PrintWriter out; // luồng gửi dữ liệu tới client

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                // Tạo luồng gửi dữ liệu tới client
                out = new PrintWriter(socket.getOutputStream(), true);
                // Thêm luồng gửi vào danh sách chung
                synchronized (clientOutputs) {
                    clientOutputs.add(out);
                }
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equals("LOGIN")) {
                        String[] credentials = in.readLine().split(",");
                        String username = credentials[0];
                        String password = credentials[1];
                        UserDAO userDAO = new UserDAO();
                        // Kiểm tra tài khoản hợp lệ
                        if (userDAO.checkLogin(username, password) != null) {
                            // Đăng nhập thành công
                            player = userDAO.checkLogin(username, password);
                            out.println("LOGIN_SUCCESS\n"
                                    + player.getId() + ","
                                    + player.getUsername() + ","
                                    + player.getPoints() + ","
                                    + player.getStatus());
                            out.flush();
                            idToWriter.put(player.getId(), out);
                            // Tạo đối tượng Player cho người chơi mới đăng nhập
                            synchronized (onlinePlayers) {
                                onlinePlayers.put(player.getId(), player);
                            }
                            try {
                                Thread.sleep(200); // ngủ 200ms
                            } catch (InterruptedException ignored) {
                            }
                            // Gửi danh sách người chơi online cho tất cả client
                            broadcastOnlinePlayers();
                        } else {
                            // Đăng nhập thất bại
                            out.println("LOGIN_FAIL");
                            out.flush();
                            // socket.close(); // Đóng kết nối với client
                            // return; // Thoát khỏi hàm run()
                        }
                    } else if (line.equals("CHALLENGE_RESPONSE_DECLINE")) {
                        int opponentId = Integer.parseInt(in.readLine());
                        PrintWriter opponentOut = idToWriter.get(opponentId);
                        if (opponentOut != null) {
                            opponentOut.println("CHALLENGE_DECLINED");
                        }
                    } else if (line.equals("CHALLENGE_RESPONSE_ACCEPT")) {
                        int opponentId = Integer.parseInt(in.readLine());
                        PrintWriter opponentOut = idToWriter.get(opponentId);

                        Player thisPlayer = getPlayerByOutputStream(out);
                        Player opponentPlayer = onlinePlayers.get(opponentId);

                        if (thisPlayer != null && opponentPlayer != null) {
                            GameRoomDAO gameRoomDAO = new GameRoomDAO();
                            GameRoom room = new GameRoom();
                            GameUser user1 = new GameUser(thisPlayer);
                            GameUser user2 = new GameUser(opponentPlayer);
                            room.setUser1(user1);
                            room.setUser2(user2);
                            if (gameRoomDAO.addGameRoom(room)) {
                                System.out.println("Game room created successfully.");
                            } else {
                                System.out.println("Failed to create game room.");
                            }
                            gameRooms.add(room);
                            synchronized (onlinePlayers) {
                                thisPlayer.setStatus("busy");
                                opponentPlayer.setStatus("busy");
                                onlinePlayers.put(thisPlayer.getId(), thisPlayer);
                                onlinePlayers.put(opponentPlayer.getId(), opponentPlayer);
                            }
                            out.println("NEW_GAME\n" + room.getId() + "," + opponentPlayer.getUsername() + ","
                                    + opponentPlayer.getPoints());
                            out.flush();
                            if (opponentOut != null) {
                                opponentOut
                                        .println("NEW_GAME\n" + room.getId() + "," + thisPlayer.getUsername() + ","
                                                + thisPlayer.getPoints());
                                opponentOut.flush();
                            }
                            broadcastOnlinePlayers();
                        }
                    } else if (line.equals("CHOOSE")) {
                        String[] credentials = in.readLine().split(",");
                        int roomId = Integer.parseInt(credentials[0]);
                        String choice = credentials[1];
                        System.out.println(choice);
                        GameRoom room = getGameRoomById(roomId);
                        if (room != null) {
                            synchronized (room) { // đồng bộ cho phòng này
                                Player thisPlayer = getPlayerByOutputStream(out);
                                if (thisPlayer != null) {
                                    if (room.getUser1().getPlayer() == thisPlayer) {
                                        room.getUser1().setChoice(choice);
                                    } else if (room.getUser2().getPlayer() == thisPlayer) {
                                        room.getUser2().setChoice(choice);
                                    }
                                    System.out.println("Player1: " + room.getUser1().getPlayer().getUsername() +
                                            " chose " + room.getUser1().getChoice());
                                    System.out.println("Player2: " + room.getUser2().getPlayer().getUsername() +
                                            " chose " + room.getUser2().getChoice());

                                    // Chỉ xử lý khi cả 2 đã chọn
                                    if (!room.getUser1().getChoice().trim().isEmpty()
                                            && !room.getUser2().getChoice().trim().isEmpty()) {
                                        System.out.println("----------------------------------");
                                        System.out.println("Player1: " + room.getUser1().getPlayer().getUsername() +
                                                " chose " + room.getUser1().getChoice());
                                        System.out.println("Player2: " + room.getUser2().getPlayer().getUsername() +
                                                " chose " + room.getUser2().getChoice());

                                        int result1 = compare(room.getUser1().getChoice(), room.getUser2().getChoice());
                                        int result2 = compare(room.getUser2().getChoice(), room.getUser1().getChoice());

                                        // Cập nhật điểm
                                        if (result1 == 1) {
                                            room.getUser1().setPoints(room.getUser1().getPoints() + 1);
                                        } else if (result1 == -1) {
                                            room.getUser2().setPoints(room.getUser2().getPoints() + 1);
                                        } else {
                                            room.getUser1().setPoints(room.getUser1().getPoints() + 0.5f);
                                            room.getUser2().setPoints(room.getUser2().getPoints() + 0.5f);
                                        }

                                        // Gửi kết quả
                                        PrintWriter out1 = idToWriter.get(room.getUser1().getPlayer().getId());
                                        PrintWriter out2 = idToWriter.get(room.getUser2().getPlayer().getId());

                                        if (out1 != null) {
                                            out1.println(
                                                    "CHOOSE_SUCCESS\n" + result1 + "," + room.getUser2().getChoice());
                                            out1.flush();
                                        }
                                        if (out2 != null) {
                                            out2.println(
                                                    "CHOOSE_SUCCESS\n" + result2 + "," + room.getUser1().getChoice());
                                            out2.flush();
                                        }

                                        // Reset lượt
                                        room.getUser1().setStatus("waiting");
                                        room.getUser2().setStatus("waiting");
                                        room.getUser1().setChoice("");
                                        room.getUser2().setChoice("");
                                    }
                                }
                            }
                        }
                    } else if (line.equals("CONTINUE_GAME")) {
                        int roomId = Integer.parseInt(in.readLine());
                        GameRoom room = getGameRoomById(roomId);
                        if (room != null) {
                            Player thisPlayer = getPlayerByOutputStream(out);
                            String status = "";
                            if (thisPlayer != null) {
                                if (room.getUser1().getPlayer() == thisPlayer) {
                                    room.getUser1().setStatus("playing");
                                    status = room.getUser2().getStatus();
                                } else if (room.getUser2().getPlayer() == thisPlayer) {
                                    room.getUser2().setStatus("playing");
                                    status = room.getUser1().getStatus();
                                }
                                if (status.equals("playing")) {
                                    room.getUser1().setChoice("");
                                    room.getUser2().setChoice("");
                                    out.println("START_GAME\n" + roomId);
                                    out.flush();
                                    PrintWriter opponentOut = idToWriter.get(room.getUser1().getPlayer() == thisPlayer
                                            ? room.getUser2().getPlayer().getId()
                                            : room.getUser1().getPlayer().getId());
                                    if (opponentOut != null) {
                                        opponentOut.println("START_GAME\n" + roomId);
                                        opponentOut.flush();
                                    }
                                } else {
                                    out.println("WAITING_FOR_OPPONENT");
                                }
                            }
                        }
                    } else if (line.equals("END_GAME")) {
                        GameRoomDAO gameRoomDAO = new GameRoomDAO();
                        UserDAO userDAO = new UserDAO();
                        int roomId = Integer.parseInt(in.readLine());
                        GameRoom room = getGameRoomById(roomId);
                        if (room != null) {
                            synchronized (room) {
                                Player thisPlayer = getPlayerByOutputStream(out);
                                out.println("END_GAME\n");
                                Player opponentPlayer = null;
                                if (room.getUser1().getPlayer() == thisPlayer) {
                                    opponentPlayer = room.getUser2().getPlayer();
                                } else if (room.getUser2().getPlayer() == thisPlayer) {
                                    opponentPlayer = room.getUser1().getPlayer();
                                }

                                if (opponentPlayer != null) {
                                    PrintWriter opponentOut = idToWriter.get(opponentPlayer.getId());
                                    if (opponentOut != null) {
                                        opponentOut.println("OPPONENT_END_GAME\n");
                                    }
                                    gameRoomDAO.updateGameRoom(room);
                                    
                                    thisPlayer.setStatus("free");
                                    opponentPlayer.setStatus("free");
                                    if (thisPlayer == room.getUser1().getPlayer()) {
                                        thisPlayer.setPoints(thisPlayer.getPoints() + room.getUser1().getPoints());
                                        opponentPlayer.setPoints(opponentPlayer.getPoints() + room.getUser2().getPoints());
                                    } else {
                                        thisPlayer.setPoints(thisPlayer.getPoints() + room.getUser2().getPoints());
                                        opponentPlayer.setPoints(opponentPlayer.getPoints() + room.getUser1().getPoints());
                                    }

                                    userDAO.updatePlayer(thisPlayer);
                                    userDAO.updatePlayer(opponentPlayer);
                                    onlinePlayers.replace(thisPlayer.getId(), thisPlayer);
                                    onlinePlayers.replace(opponentPlayer.getId(), opponentPlayer);
                                    gameRooms.remove(room);
                                    broadcastOnlinePlayers();
                                }
                            }
                        }
                    } else if (line.equals("CHALLENGE")) {
                        int opponentId = Integer.parseInt(in.readLine());
                        PrintWriter opponentOut = idToWriter.get(opponentId);
                        Player thisPlayer = null;
                        for (Map.Entry<Integer, PrintWriter> entry : idToWriter.entrySet()) {
                            if (entry.getValue() == out) {
                                thisPlayer = onlinePlayers.get(entry.getKey());
                                break;
                            }
                        }
                        if (opponentOut != null) {
                            opponentOut.println("CHALLENGE\n" + thisPlayer);
                        }
                    }
                }

                // Nhận thông tin đăng nhập từ client

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                // Khi client disconnect, xóa khỏi danh sách online
                if (player != null) {
                    synchronized (onlinePlayers) {
                        onlinePlayers.remove(player.getId());
                    }
                    broadcastOnlinePlayers();
                }
                // Xóa luồng gửi khỏi danh sách
                synchronized (clientOutputs) {
                    clientOutputs.remove(out);
                }
                try {
                    socket.close();
                } catch (IOException e) {
                }
            }
        }
    }

}
