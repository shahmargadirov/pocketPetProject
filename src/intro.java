import javax.swing.*;

public class intro {
        public intro(JLayeredPane lp) {

        ImageIcon gif = new ImageIcon(
                getClass().getResource("GIF/intro.gif")
        );
        JLabel chatLabel = new JLabel(gif);
        chatLabel.setBounds(0, 0, 250, 250);

        lp.add(chatLabel, Integer.valueOf(7));
        lp.repaint();

        Timer removeTimer = new Timer(26000, e -> {
            lp.remove(chatLabel);
            lp.revalidate();
            lp.repaint();
        });
        removeTimer.setRepeats(false); // only run once
        removeTimer.start();
    }
}
