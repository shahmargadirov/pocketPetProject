import java.awt.*;
import javax.swing.*;

public class chatMessageUI {
    public chatMessageUI(JLayeredPane lp, String msg) {

        ImageIcon chatImg = new ImageIcon(
                getClass().getResource("Images/ChatBox.png")
        );

        JLabel chatLabel = new JLabel(chatImg);
        chatLabel.setBounds(0, 0, 250, 250);

        JTextArea text = new JTextArea(msg);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setEditable(false);
        text.setFocusable(false);
        text.setOpaque(false);
        text.setFont(new Font("Arial", Font.PLAIN, 13));
        text.setForeground(Color.WHITE);
        text.setBounds(13, 162, 200, 70);

        lp.add(chatLabel, Integer.valueOf(5));
        lp.add(text, Integer.valueOf(6));

        lp.repaint();

        // Timer to remove the message after 5 seconds (5000 ms)
        Timer removeTimer = new Timer(3000, e -> {
            lp.remove(chatLabel);
            lp.remove(text);
            lp.revalidate();
            lp.repaint();
        });
        removeTimer.setRepeats(false); // only run once
        removeTimer.start();
    }
}

