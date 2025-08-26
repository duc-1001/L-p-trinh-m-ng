package view;

import javax.swing.*;

import client.Client;
import model.Player;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class MainFRM extends JFrame {
	private JTable playerTable;
	private JButton challengeButton;
	private JButton rankingButton;
	private Player currentPlayer;
	private JLabel welcomeLabel;

	public MainFRM(Player player) {
		this.currentPlayer = player;
		setTitle("Sảnh chính - Xin chào " + player.getUsername());
		setSize(600, 400);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		welcomeLabel = new JLabel("Xin chào, " + player.getUsername() + "!", SwingConstants.CENTER);
		welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));

		// Bảng danh sách người chơi online (thêm cột ID)
		String[] columnNames = { "ID", "Tên", "Điểm", "Trạng thái" };
		playerTable = new JTable(new Object[0][0], columnNames);
		JScrollPane scrollPane = new JScrollPane(playerTable);

		// Nút thách đấu và xem bảng xếp hạng
		challengeButton = new JButton("Thách đấu");
		rankingButton = new JButton("Bảng xếp hạng");

		JPanel buttonPanel = new JPanel();
		buttonPanel.add(challengeButton);
		buttonPanel.add(rankingButton);

		setLayout(new BorderLayout(10, 10));
		add(welcomeLabel, BorderLayout.NORTH);

		JPanel panelCenter = new JPanel();
		panelCenter.setLayout(new BoxLayout(panelCenter, BoxLayout.Y_AXIS));
		JLabel listLabel = new JLabel("Danh sách người chơi online:");
		listLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		panelCenter.add(listLabel);
		panelCenter.add(scrollPane);

		add(panelCenter, BorderLayout.CENTER);
		add(buttonPanel, BorderLayout.SOUTH);

		// Sự kiện nút thách đấu
		challengeButton.addActionListener(e -> {
			int row = playerTable.getSelectedRow();
			if (row == -1) {
				JOptionPane.showMessageDialog(this, "Hãy chọn một người chơi để thách đấu!");
				return;
			}
			int opponentId = Integer.parseInt(playerTable.getValueAt(row, 0).toString());
			String opponent = playerTable.getValueAt(row, 1).toString();
			String status = playerTable.getValueAt(row, 3).toString();
			if (status.equals("busy")) {
				JOptionPane.showMessageDialog(this, "Người chơi này đang bận!");
				return;
			}
			try {
				Socket socket = client.Client.getSocket();
				if (socket != null && !socket.isClosed()) {
					PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
					out.println("CHALLENGE\n" + opponentId); // hoặc opponent
					JOptionPane.showMessageDialog(this,
							"Đã gửi lời mời thách đấu tới " + opponent);
				} else {
					JOptionPane.showMessageDialog(this, "Không thể kết nối tới server!");
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Lỗi gửi thách đấu: " + ex.getMessage());
			}
		});

		// Sự kiện nút xem bảng xếp hạng
		rankingButton.addActionListener(e -> {
			RankFRM rankFRM = new RankFRM(this);
			rankFRM.setVisible(true);
			this.setVisible(false);
		});
	}

	public void updateOnlinePlayers(List<Player> players) {
		players.removeIf(p -> p.getId() == currentPlayer.getId());

		if (players.isEmpty()) {
			Object[][] data = { { "", "Không có ai online", "", "" } };
			playerTable.setModel(new javax.swing.table.DefaultTableModel(
					data,
					new String[] { "ID", "Tên", "Điểm", "Trạng thái" }));
			return;
		}

		Object[][] data = new Object[players.size()][4];
		for (int i = 0; i < players.size(); i++) {
			Player p = players.get(i);
			data[i][0] = p.getId();
			data[i][1] = p.getUsername();
			data[i][2] = p.getPoints();
			data[i][3] = p.getStatus();
		}

		playerTable.setModel(new javax.swing.table.DefaultTableModel(
				data,
				new String[] { "ID", "Tên", "Điểm", "Trạng thái" }) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // không cho sửa dữ liệu
			}
		});

		// Chỉ cho chọn 1 dòng
		playerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	}

	public void hideAllJOptionPanes() {
		for (Window window : Window.getWindows()) {
			if (window instanceof JDialog) {
				JDialog dialog = (JDialog) window;
				if (dialog.getContentPane().getComponentCount() > 0 &&
						dialog.getContentPane().getComponent(0) instanceof JOptionPane) {
					dialog.dispose(); // đóng JOptionPane này
				}
			}
		}
	}

	public void showChallengeNotify(Player opponent) {
		int option = JOptionPane.showOptionDialog(
				this,
				"Bạn đã bị " + opponent.getUsername() + " thách đấu!\nBạn có muốn chấp nhận?",
				"Thông báo thách đấu",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.INFORMATION_MESSAGE,
				null,
				new Object[] { "Chấp nhận", "Từ chối" },
				"Chấp nhận");
		if (option == JOptionPane.YES_OPTION) {
			try {
				PrintWriter out = new PrintWriter(Client.getSocket().getOutputStream(), true);
				out.println("CHALLENGE_RESPONSE_ACCEPT\n" + opponent.getId());
			} catch (IOException ex) {
				ex.printStackTrace();
				javax.swing.JOptionPane.showMessageDialog(this,
						"Không thể gửi phản hồi tới server!",
						"Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
			}
		} else {
			try {
				PrintWriter out = new PrintWriter(Client.getSocket().getOutputStream(), true);
				out.println("CHALLENGE_RESPONSE_DECLINE\n" + opponent.getId());
			} catch (IOException ex) {
				ex.printStackTrace();
				javax.swing.JOptionPane.showMessageDialog(this,
						"Không thể gửi phản hồi tới server!",
						"Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	public void showChallengeDeclinedMessage() {
		JOptionPane.showMessageDialog(this, "Lời thách đấu của bạn đã bị từ chối.");
	}

	public void showGameStartedMessage() {
		JOptionPane.showMessageDialog(this, "Trận đấu đã bắt đầu!");
	}

	public void showOpponentLeftMessage() {
		JOptionPane.showMessageDialog(this, "Đối thủ đã rời trận đấu.");
	}

	public Player getCurrentPlayer() {
		return this.currentPlayer;
	}
}