package client;

import javax.swing.*;
import java.awt.*;

public class BoardPanel extends JPanel {

    private JButton[][] cells;
    private GameClient client;
    private boolean active;

    public BoardPanel(GameClient client) {
        this.client = client;
        this.active = false;

        setLayout(new GridLayout(3, 3, 5, 5));

        cells = new JButton[3][3];

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {

                final int selectedRow = row;
                final int selectedCol = col;

                JButton button = new JButton("");
                button.setFont(new Font("Arial", Font.BOLD, 45));
                button.setForeground(Color.BLACK);
                button.setBackground(Color.WHITE);

                button.addActionListener(e -> {
                    if (active && button.getText().isEmpty()) {
                        client.sendMessage(
                                "MOVE|" + selectedRow + "|" + selectedCol
                        );
                    }
                });

                cells[row][col] = button;
                add(button);
            }
        }

    }


    public void updateBoard(String data) {
        System.out.println("UPDATE BOARD APELAT: " + data);

        String[] values = data.split("\\|");

        for (int i = 0; i < 9; i++) {
            int row = i / 3;
            int col = i % 3;

            String value = values[i];

            cells[row][col].setText(
                    value.equals("_") ? "" : value
            );

            cells[row][col].setFont(
                    new Font("Arial", Font.BOLD, 60)
            );

            cells[row][col].setForeground(Color.RED);

            System.out.println("Celula [" + row + "][" + col + "] = " + value);
        }

        repaint();
    }


    public void setActive(boolean active) {
        this.active = active;
    }

    public void clearBoard() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                cells[row][col].setText("");
            }
        }
    }
}