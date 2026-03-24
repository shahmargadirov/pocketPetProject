import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.*;

public class pomodoro extends JFrame implements ActionListener {

    enum SessionType {
        POMODORO,
        REST
    }

    SessionType currentSession = SessionType.POMODORO;

    JButton startPauseBTN;
    JLabel timerLabel;
    JLabel currentObjective;

    Timer timer;
    Timer animationTimer;

    int totalSeconds = 25 * 60;
    int remainingSeconds;

    boolean running = false;
    boolean initiated = false;

    double animatedProgress = 0.0;
    double targetProgress = 0.0;
    boolean increasing = true;

    int maxBarHeight = 250;
    Font InterBoldSixtyFour;
    Font InterBoldFourteen;

    JPanel progressBar;

    int loops = 1;
    DogStatus dogstat = new DogStatus();
    private dogUI dogUIRef;

    ImageIcon startBTN_unfocused = new ImageIcon(
            getClass().getResource("UI/Pomodoro/Start1.png")
    );
    ImageIcon startBTN_focused = new ImageIcon(
            getClass().getResource("UI/Pomodoro/Start2.png")
    );
    ImageIcon pauseBTN_unfocused = new ImageIcon(
            getClass().getResource("UI/Pomodoro/Pause1.png")
    );
    ImageIcon pauseBTN_focused = new ImageIcon(
            getClass().getResource("UI/Pomodoro/Pause2.png")
    );
    ImageIcon resumeBTN_unfocused = new ImageIcon(
            getClass().getResource("UI/Pomodoro/Resume1.png")
    );
    ImageIcon resumeBTN_focused = new ImageIcon(
            getClass().getResource("UI/Pomodoro/Resume2.png")
    );

    pomodoro(dogUI dogUIRef) {
        this.dogUIRef = dogUIRef;
        getFontsReady();
        JLayeredPane lp = new JLayeredPane();
        setTitle("pomodoro");
        setContentPane(lp);
        setSize(265, 288);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        setVisible(true);
        this.setResizable(false);

        JPanel background = new JPanel();
        background.setBounds(0, 0, 265, 288);
        background.setBackground(new Color(41, 41, 41));

        progressBar = new JPanel();
        progressBar.setBounds(0, 250, 250, 0);

        timerLabel = new JLabel("00:00");
        timerLabel.setFont(InterBoldSixtyFour);
        timerLabel.setForeground(Color.white);
        timerLabel.setBounds(34, 85, 181, 50);
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        currentObjective = new JLabel("Pomodoro");
        currentObjective.setFont(InterBoldFourteen);
        currentObjective.setBounds(85, 53, 80, 32);
        currentObjective.setForeground(Color.white);
        currentObjective.setHorizontalAlignment(SwingConstants.CENTER);

        startPauseBTN = new JButton(startBTN_unfocused);
        startPauseBTN.setBounds(82, 156, 85, 32);
        startPauseBTN.addActionListener(this);
        startPauseBTN.setRolloverIcon(startBTN_focused);
        startPauseBTN.setOpaque(false);
        startPauseBTN.setContentAreaFilled(false);
        startPauseBTN.setBorderPainted(false);
        startPauseBTN.setFocusPainted(false);

        lp.add(background, Integer.valueOf(0));
        lp.add(progressBar, Integer.valueOf(1));
        lp.add(currentObjective, Integer.valueOf(2));
        lp.add(timerLabel, Integer.valueOf(2));
        lp.add(startPauseBTN, Integer.valueOf(2));

        
        // This is the main timer
        timer = new Timer(100, e -> {

            int mins = remainingSeconds / 60;
            int secs = remainingSeconds % 60;
            timerLabel.setText(String.format("%02d:%02d", mins, secs));

            if (increasing) {
                int elapsed = totalSeconds - remainingSeconds;
                targetProgress = elapsed / (double) totalSeconds;
            } else {
                targetProgress = remainingSeconds / (double) totalSeconds;
            }

            remainingSeconds--;

            if (remainingSeconds < 0) {
                timer.stop();
                animationTimer.stop();
                running = false;

                if (currentSession == SessionType.POMODORO) {
                    System.out.println(loops);
                    if (loops >= 4){
                        totalSeconds = 30 * 60;
                        loops = 1;
                        dogstat.addHeart();
                        if (dogUIRef != null) {
                            dogUIRef.updateHearts();
                        }
                    } else {
                        loops += 1;
                    }
                    startSession(SessionType.REST);
                } else {

                    startSession(SessionType.POMODORO);
                }
            }
        });

        // This plays the smooth bar animation for the timer
        animationTimer = new Timer(16, e -> {
            animatedProgress += (targetProgress - animatedProgress) * 0.15;
            int height = (int) (animatedProgress * maxBarHeight);
            int newY = 250 - height;
            progressBar.setBounds(0, newY, 250, height);
            progressBar.repaint();
        });
        setVisible(true);
    }

    void startSession(SessionType type) {
        currentSession = type;
        remainingSeconds = totalSeconds;

        if (type == SessionType.POMODORO) {
            increasing = true;
            animatedProgress = 0.0;
            targetProgress = 0.0;
            progressBar.setBackground(new Color(255, 195, 0));
            currentObjective.setText("Pomodoro");
        } else {
            increasing = false;
            animatedProgress = 1.0;
            targetProgress = 1.0;
            progressBar.setBackground(new Color(25, 196, 91));
            currentObjective.setText("Rest Time");
        }

        timer.start();
        animationTimer.start();
        running = true;
        initiated = true;

        startPauseBTN.setIcon(pauseBTN_unfocused);
        startPauseBTN.setRolloverIcon(pauseBTN_focused);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (!running) {
            if (!initiated) {
                startSession(SessionType.POMODORO);
            } else {
                timer.start();
                animationTimer.start();
                running = true;

                startPauseBTN.setIcon(pauseBTN_unfocused);
                startPauseBTN.setRolloverIcon(pauseBTN_focused);
            }
        } else {
            timer.stop();
            animationTimer.stop();
            running = false;

            startPauseBTN.setIcon(resumeBTN_unfocused);
            startPauseBTN.setRolloverIcon(resumeBTN_focused);
        }
    }

    public void getFontsReady() {
        try {
            InterBoldSixtyFour = Font.createFont(
                    Font.TRUETYPE_FONT,
                    getClass().getResourceAsStream("/Fonts/Inter_24pt-Regular.ttf"))
                    .deriveFont(64f);

            InterBoldFourteen = InterBoldSixtyFour.deriveFont(14f);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(InterBoldSixtyFour);

        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }
    }
}
