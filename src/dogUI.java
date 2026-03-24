import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import javax.swing.*;

public class dogUI extends JFrame implements MouseListener, ActionListener{
    JButton calendarBtn;
    JButton pomodoroBtn; 
    ImageIcon dogEmotes, dogEmotes2 ;
    JLayeredPane lp;

    JLabel gifLbl;
    JLabel hearts;
    JLabel label;
    JLabel dog;
    JLabel dogMoodTxt;
    Font InterBoldTen;

    // Gifs 
    ImageIcon gif;
    ImageIcon dogCelebrating;
    ImageIcon dogIdle1;
    ImageIcon dogIdle2;
    ImageIcon calendarIcon = new ImageIcon(getClass().getResource("UI/Dog/calendarIcon.png"));
    ImageIcon pomodoroIcon = new ImageIcon(getClass().getResource("UI/Dog/tomato.png"));

    DogStatus dogstat = new DogStatus();

    public static calendarUI calendarWindow = null;
    public static pomodoro pomodoroWindow = null;
    
    public dogUI(){
        super("doggo");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        lp = new JLayeredPane();
        this.setContentPane(lp);
        this.setSize(265,288);
        this.setLayout(null);
        this.setResizable(false);

        label = new JLabel();
        dogEmotes = new ImageIcon(getClass().getResource("Images/Blink.png"));
        dogEmotes2 = new ImageIcon(getClass().getResource("Images/Chilling.png"));
        hearts = new JLabel();

        label.setBounds(0,0,250,250);
        label.setBackground(Color.black);
        label.setOpaque(true);

        calendarBtn = new JButton(calendarIcon);
        pomodoroBtn = new JButton(pomodoroIcon);

        calendarBtn.setBounds(7,212,30,30);
        pomodoroBtn.setBounds(45,212,30,30);
        calendarBtn.setOpaque(false);
        calendarBtn.setBorder(null);
        calendarBtn.setContentAreaFilled(false); 
        calendarBtn.addActionListener(this);

        hearts.setBounds(5,4,62,18);
        hearts.setText(dogstat.getHeartBar());

        dogMoodTxt = new JLabel();
        dogMoodTxt.setBounds(5,19,100,11);
        dogMoodTxt.setForeground(Color.white);
        dogMoodTxt.setText(dogstat.getMood());

        
        hearts.setForeground(Color.white);     

        pomodoroBtn.setOpaque(false);
        pomodoroBtn.setBorder(null);
        pomodoroBtn.setContentAreaFilled(false); 
        pomodoroBtn.addActionListener(this);
        
        gif = new ImageIcon(getClass().getResource("GIF/floof.gif"));
        gifLbl = new JLabel(gif);
        gifLbl.setBounds(0, 0, 250, 250);

        dogCelebrating = new ImageIcon(getClass().getResource("GIF/dogCelebrating.gif"));
        dogIdle1 = new ImageIcon(getClass().getResource("GIF/blinking.gif"));
        dogIdle2 = new ImageIcon(getClass().getResource("GIF/wiggling.gif"));
        
        lp.add(calendarBtn , Integer.valueOf(1));
        lp.add(pomodoroBtn, Integer.valueOf(1));
        lp.add(label, Integer.valueOf(1));
        lp.add(hearts, Integer.valueOf(2));
        lp.add(dogMoodTxt, Integer.valueOf(2));
        lp.addMouseListener(this);
        lp.setVisible(true); 
        this.setVisible(true);
        new chatMessageUI(lp,"\n\nIm feeling " + dogstat.getMood() + "!"); 
       new intro(lp);
       idleAnims();
    }

    public void celebration(){        
        lp.remove(gifLbl);
        lp.remove(label);

        dogCelebrating.getImage().flush();
        dogCelebrating = new ImageIcon(getClass().getResource("GIF/dogCelebrating.gif"));
        label.setIcon(dogCelebrating);

        gif.getImage().flush();
        gif = new ImageIcon(getClass().getResource("GIF/floof.gif"));
        gifLbl.setIcon(gif);
 
        lp.add(gifLbl, Integer.valueOf(2));
        lp.add(label, Integer.valueOf(1));
        lp.revalidate();
        lp.repaint();
    }

    public void idleAnims(){
        lp.remove(label);
        int randomNumber = (int) (Math.random() * 2) + 1;
        dogIdle2.getImage().flush();
        dogIdle2 = new ImageIcon(getClass().getResource("GIF/wiggling.gif"));
        label.setIcon(dogIdle1);
        lp.add(label, Integer.valueOf(1));
        lp.revalidate();
        lp.repaint();
    }

    public void calendarOpenUI() {
        if (calendarWindow == null) {
            calendarWindow = new calendarUI(this);
            calendarWindow.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent f) {
                    calendarWindow = null;
                }
            });
        } else {
            calendarWindow.toFront();
            calendarWindow.requestFocus();
        }
    }

    public void pomodoroIconUI() {
        if (pomodoroWindow == null) {
            pomodoroWindow = new pomodoro(this);

            pomodoroWindow.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    pomodoroWindow = null;
                }
            });
        } else {
            pomodoroWindow.toFront();
            pomodoroWindow.requestFocus();
        }
    }
    
    public void updateHearts() {
        celebration();
        hearts.setText(dogstat.getHeartBar());
        hearts.revalidate();
        hearts.repaint();
        dogMoodTxt.setText(dogstat.getMood());
        dogMoodTxt.revalidate();
        dogMoodTxt.repaint();
    }


    public void getFontsReady(){
        try {
            InterBoldTen = Font.createFont(
                Font.TRUETYPE_FONT,
                getClass().getResourceAsStream("/Fonts/Inter_24pt-Regular.ttf")) 
                .deriveFont(15f);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(InterBoldTen);

        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        new chatMessageUI(lp,"\n\nIm feeling " + dogstat.getMood() + "!"); 
    }
    @Override
    public void mousePressed(MouseEvent e) {
        // celebration();
    }
    @Override
    public void mouseReleased(MouseEvent e) {
    }
    @Override
    public void mouseEntered(MouseEvent e) {
    }
    @Override
    public void mouseExited(MouseEvent e) {
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == calendarBtn) {
            calendarOpenUI();
        }
        if (e.getSource() == pomodoroBtn) {
            pomodoroIconUI();
        }
    }
}
