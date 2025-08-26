package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.lang.reflect.Array;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import dao.UserDAO;
import model.Player;

public class RankFRM extends JFrame {
    private DefaultTableModel tableModel;
    private JTable table;
    private MainFRM mainFrm;

    public RankFRM(MainFRM mainFrm) {
        this.mainFrm = mainFrm;
        setTitle("Bảng xếp hạng");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columnNames = { "Hạng", "Tên", "Điểm" };
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(650, 200));

        JButton backButton = new JButton("Quay lại");
        
        backButton.addActionListener(e -> {
            this.setVisible(false);
            mainFrm.setVisible(true);
        });

        add(scrollPane, BorderLayout.CENTER);
        add(backButton, BorderLayout.SOUTH);

        this.getRanking();
    }

    public void getRanking() {
        UserDAO userDAO = new UserDAO();
        ArrayList<Player> players = userDAO.rankingPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            Object[] row = { i + 1, p.getUsername(), p.getPoints() };
            tableModel.addRow(row);
        }
    }
}
