import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import javax.swing.border.Border;

public class calendarUI extends JFrame implements MouseListener, ActionListener{
    
    // Calendar Items
    JTable j;
    private final Map<Point, Color> cellColors = new HashMap<>();
    JLabel monthTextBG;
    JLabel monthText;
    JLabel monthPlusTXT;
    JLabel monthMinusTXT;

    JButton monthPlus;
    JButton monthMinus;

    int currentMonthSelected = 12;
    int currentYearSelected = 2025;

    DogStatus dogstat = new DogStatus();

    String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
    String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    String[][] data = generateMonth(currentYearSelected, currentMonthSelected);
    String formattedDate = null;

    ImageIcon monthPlusUIimg = new ImageIcon(
            getClass().getResource("UI/Calendar/monthPlusUI.png")
    );
    ImageIcon monthMinusUIimg = new ImageIcon(
            getClass().getResource("/UI/Calendar/monthMinusUI.png")
    );
    ImageIcon monthTitleBarUIimg = new ImageIcon(
            getClass().getResource("UI/Calendar/monthTitleBar.png")
    );

    // Planner Items
    JFrame f2;
    JLabel fullDayDate;
    JButton addClassBtn;
    JPanel p2;

    Font InterBold;
    Font InterBoldSmall;
    Font InterBoldTen;

    int row, col;
    int pastRow, pastCol;

    public static boolean plannerOpen = false;
    
    int lemmeTest = -30;
    Border lineBorder = BorderFactory.createLineBorder(Color.RED, 1);   
    
    dataEditor editor = new dataEditor();
    private dogUI dogUIRef;

    
    ImageIcon addClassUIimg = new ImageIcon(getClass().getResource("UI/Planner/addNewClassUI.png"));
    ImageIcon deleteClassUIimg = new ImageIcon(getClass().getResource("UI/Planner/deleteClass.png"));
    ImageIcon saveClassUIimg = new ImageIcon(getClass().getResource("UI/Planner/saveClass.png"));
    ImageIcon saveClass2UIimg = new ImageIcon(getClass().getResource("UI/Planner/saveClass2.png"));
    ImageIcon editClassUIimg = new ImageIcon(getClass().getResource("UI/Planner/editClass.png"));
    ImageIcon editClass2UIimg = new ImageIcon(getClass().getResource("UI/Planner/editClass2.png"));
    ImageIcon saveEditUIimg = new ImageIcon(getClass().getResource("UI/Planner/saveEdit.png"));
    ImageIcon saveEdit2UIimg = new ImageIcon(getClass().getResource("UI/Planner/saveEdit2.png"));
    ImageIcon addAssignmentUIimg = new ImageIcon(getClass().getResource("UI/Planner/addAssignment.png"));
    ImageIcon semiColonUIimg = new ImageIcon(getClass().getResource("UI/Planner/semicolon.png"));
    ImageIcon turnINUIimg = new ImageIcon(getClass().getResource("UI/Planner/turnIn.png"));
    ImageIcon turnIN2UIimg = new ImageIcon(getClass().getResource("UI/Planner/turnIn2.png"));


    calendarUI(dogUI dogUIRef) {
        this.dogUIRef = dogUIRef;
        getFontsReady();
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setTitle("Calendar");

        // Table related
        j = new JTable(data, columnNames){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        j.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {

            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            c.setBackground(Color.WHITE);
            Color color = cellColors.get(new Point(row, column));
            if (color != null) {
                c.setBackground(color);
            }
            if (isSelected) {
                c.setBackground(new Color(180, 180, 180));
            }

            return c;
        }
        });
        j.setModel(new DefaultTableModel(data, columnNames));
        j.setColumnSelectionAllowed(false);
        j.setRowSelectionAllowed(false);
        j.setRowHeight(50);
        j.setBounds(0, 0, 200, 400);
        j.addMouseListener(this);
        this.setLayout(null);
        loadCellColors();
        JScrollPane sp = new JScrollPane(j);
        sp.setBounds(70,125 + lemmeTest,600,323);

        // TEXT LABELS
        monthText = new JLabel();
        monthTextBG = new JLabel(monthTitleBarUIimg);
        monthText.setText(months[currentMonthSelected-1] + "\n " + currentYearSelected);
        monthText.setBounds(0,0,258,50);
        monthTextBG.setBounds(241,50 + lemmeTest,258,50);
        monthText.setHorizontalAlignment(SwingConstants.CENTER);
        monthText.setFont(InterBold);
        monthTextBG.add(monthText);

        monthPlusTXT = new JLabel("month");
        monthPlusTXT.setHorizontalAlignment(SwingConstants.CENTER);
        monthPlusTXT.setFont(InterBoldSmall);

        monthMinusTXT = new JLabel("month");
        monthMinusTXT.setHorizontalAlignment(SwingConstants.CENTER);
        monthMinusTXT.setFont(InterBoldSmall);

        // BUTTON
        monthPlus = new JButton(monthPlusUIimg);
        monthPlus.setBounds(670 - 172,50 + lemmeTest,171,50);
        monthPlus.addActionListener(this);
        monthPlus.setOpaque(false);
        monthPlus.setContentAreaFilled(false); 
        monthPlus.add(monthPlusTXT);

        monthMinus = new JButton(monthMinusUIimg);
        monthMinus.setBounds(170 - 100,50 + lemmeTest,171,50);
        monthMinus.addActionListener(this);
        monthMinus.setOpaque(false);
        monthMinus.setContentAreaFilled(false); 
        monthMinusTXT.setAlignmentX(Component.RIGHT_ALIGNMENT);
        monthMinus.add(monthMinusTXT);

        this.add(monthPlus);
        this.add(monthMinus);
        this.add(monthTextBG);
        this.add(sp);
        this.setSize(750, 550);
        this.setVisible(true);
        this.setResizable(false);
        this.setLocation(1920/2 - 750/2,1080/2 - 550/2);

    }
    public void assignmentPlannerUI(int day) {
        if (!plannerOpen) {
            f2 = new JFrame();
            f2.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f2.setTitle("Planner");
            f2.setLayout(null);
            f2.setSize(350, 550);
            f2.setResizable(false);
            f2.setLocation(1920/2 - 350/2 + 550,1080/2 - 550/2);
            f2.setVisible(true);
            plannerOpen = true;
        }

        f2.getContentPane().removeAll();
        f2.repaint();
        f2.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                plannerOpen = false;
            }
        });
        
        // TEXT
        fullDayDate = new JLabel(months[currentMonthSelected-1] + " " + day  + " " + currentYearSelected);
        fullDayDate.setBounds(0,27,335,39);
        fullDayDate.setHorizontalAlignment(SwingConstants.CENTER);        
        fullDayDate.setFont(InterBold);
        // fullDayDate.setBorder(lineBorder);
        f2.add(fullDayDate);

        // SCROLL BAR
        p2 = new JPanel();
        p2.setLayout(new BoxLayout(p2, BoxLayout.Y_AXIS));

        addClassBtn = new JButton(addClassUIimg);
        addClassBtn.addActionListener(this);
        addClassBtn.setOpaque(false);
        addClassBtn.setContentAreaFilled(false); 
        addClassBtn.setMaximumSize(new Dimension(311, 76));
        addClassBtn.setPreferredSize(new Dimension(311, 76));
        addClassBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        p2.add(addClassBtn);
        // addClassBtn.setBorder(lineBorder);

        JScrollPane sp2 = new JScrollPane(p2);
        sp2.setOpaque(false);
        sp2.setBounds(12, 80, 314, 400); 
        f2.add(sp2);
        f2.revalidate();
        f2.repaint();
    }
    // ___________________________________________________________________________________________________
    // ___________________________________________________________________________________________________
    // ___________________________________________________________________________________________________

    public void loadClassUI(JLayeredPane ohGOD, String courseName, String assignmentName, String time, String assignmentType){
        JLayeredPane newClass = ohGOD;
        newClass.setAlignmentX(Component.LEFT_ALIGNMENT);
        newClass.setMaximumSize(new Dimension(311, 100));
        newClass.setPreferredSize(new Dimension(311, 100));
        newClass.setBackground(new Color(238,238,238));

        JPanel design1 = new JPanel();
        design1.setBounds(0,0,311,33);
        design1.setBackground(new Color(217,217,217));
        JPanel design2 = new JPanel();
        design2.setBounds(0,37,222,25);
        design2.setBackground(new Color(217,217,217));
        JPanel design3 = new JPanel();
        design3.setBounds(0,66,69,27);
        design3.setBackground(new Color(217,217,217));
        JPanel design4 = new JPanel();
        design4.setBounds(69,66,55,27);
        design4.setBackground(new Color(255,98,98));
        JPanel design5 = new JPanel();
        design5.setBounds(128,66,94,27);
        design5.setBackground(new Color(217,217,217));

        // TEXTS
        JLabel courseName_txt = new JLabel();
        courseName_txt.setBounds(7,4,215,25);
        courseName_txt.setBorder(null);
        courseName_txt.setFont(InterBoldSmall);

        JLabel assignmentName_txt = new JLabel();
        assignmentName_txt.setBounds(7,44,215,11);
        assignmentName_txt.setFont(InterBoldTen);

        JTextField assignmentName_txf = new JTextField();
        assignmentName_txf.setText(assignmentName);


        JLabel timeDue_txtDesign = new JLabel();
        timeDue_txtDesign.setBounds(7,74,48,11);
        timeDue_txtDesign.setFont(InterBoldTen);
        timeDue_txtDesign.setText("Time Due:");

        JLabel timeDue_txt = new JLabel();
        timeDue_txt.setBounds(73,75,48,9);
        timeDue_txt.setFont(InterBoldTen);
       
        JLabel typeAssignment_txt = new JLabel();
        typeAssignment_txt.setBounds(135,74,80,11);
        typeAssignment_txt.setFont(InterBoldTen);
        
        // BUTTONS
        JButton deleteButton = new JButton();
        deleteButton.addActionListener(this);
        deleteButton.setBounds(297,0,14,14);
        deleteButton.setBorder(null);
        deleteButton.setIcon(deleteClassUIimg);

        JButton editButton = new JButton(editClassUIimg);
        editButton.setBounds(238,66,57,27);
        editButton.setOpaque(false);
        editButton.setBorder(null);
        editButton.setContentAreaFilled(false); 
        editButton.setRolloverIcon(editClass2UIimg);
        editButton.addActionListener(this);

        JButton assignmentTurnInBtn = new JButton(turnINUIimg);
        assignmentTurnInBtn.setBounds(238,37,57,25);
        assignmentTurnInBtn.setOpaque(false);
        assignmentTurnInBtn.setBorder(null);
        assignmentTurnInBtn.setContentAreaFilled(false); 
        assignmentTurnInBtn.setRolloverIcon(turnIN2UIimg);
        assignmentTurnInBtn.addActionListener(this);
        

        // all function inputs
        courseName_txt.setText(courseName);
        assignmentName_txt.setText(assignmentName);
        timeDue_txt.setText(time);
        typeAssignment_txt.setText("Type: " + assignmentType);

        // importing 
        newClass.add(design1, new Integer(0));
        newClass.add(design2, new Integer(0));
        newClass.add(design3, new Integer(0));
        newClass.add(design4, new Integer(0));
        newClass.add(design5, new Integer(0));

        newClass.add(deleteButton, new Integer(2));
        newClass.add(editButton, new Integer(2));

        newClass.add(courseName_txt, new Integer(2));
        newClass.add(assignmentName_txt, new Integer(2));
        newClass.add(timeDue_txtDesign, new Integer(2));
        newClass.add(timeDue_txt, new Integer(2));
        newClass.add(typeAssignment_txt, new Integer(2));
        newClass.add(assignmentTurnInBtn, new Integer(2));

        String hour = time.substring(0, 2);     
        String minutes = time.substring(3, 5);   
        String amPm = time.substring(6, 8);  

        JLabel hour_lbl = new JLabel(hour);
        JLabel minutes_lbl = new JLabel(minutes);
        JLabel amPm_lbl = new JLabel(amPm);


        newClass.putClientProperty("className", courseName_txt);
        newClass.putClientProperty("assignmentName", assignmentName_txf);
        newClass.putClientProperty("asgnmtType", typeAssignment_txt);
        newClass.putClientProperty("turnedIn", assignmentTurnInBtn);
        
        newClass.putClientProperty("hourDue", hour_lbl);
        newClass.putClientProperty("minuteDue", minutes_lbl);
        newClass.putClientProperty("midday", amPm_lbl);

        newClass.setLayout(null);

        p2.add(newClass, 0);
        p2.revalidate();
        p2.repaint();
    }
    public void loadEditClassUI(JLayeredPane ohGOD,String courseName, String assignmentName, String hour, String minute, String assignmentTypeStr){
        JLayeredPane newClass = ohGOD;

        newClass.setAlignmentX(Component.LEFT_ALIGNMENT);
        newClass.setMaximumSize(new Dimension(311, 100));
        newClass.setPreferredSize(new Dimension(311, 100));
        newClass.setBackground(new Color(238,238,238));

        JPanel design1 = new JPanel();
        design1.setBounds(0,0,311,33);
        design1.setBackground(new Color(217,217,217));
        JPanel design2 = new JPanel();
        design2.setBounds(0,37,222,25);
        design2.setBackground(new Color(217,217,217));
        JPanel design3 = new JPanel();
        design3.setBounds(5,66,28,28);
        design3.setBackground(new Color(217,217,217));
        JPanel design4 = new JPanel();
        design4.setBounds(39,66,28,28);
        design4.setBackground(new Color(217,217,217));

        // TEXTS
        JLabel courseName_txt = new JLabel();
        courseName_txt.setBounds(7,4,215,25);
        courseName_txt.setBorder(null);
        courseName_txt.setFont(InterBoldSmall);

        JTextField assignmentName_txt = new JTextField();
        assignmentName_txt.setBounds(6,43,211,14);
        assignmentName_txt.setFont(InterBoldTen);

        JLabel timeDue_txtDesign = new JLabel();
        timeDue_txtDesign.setBounds(7,74,48,11);
        timeDue_txtDesign.setBorder(null);
        timeDue_txtDesign.setFont(InterBoldTen);
        
        
        JTextField timeDueHour_txt = new JTextField();
        timeDueHour_txt.setBounds(9,70,20,20);
        timeDueHour_txt.setBorder(null);
        timeDueHour_txt.setFont(InterBoldTen);
        timeDueHour_txt.setText("HH");
        timeDueHour_txt.setHorizontalAlignment(SwingConstants.CENTER);


        JTextField timeDueMinute_txt = new JTextField();
        timeDueMinute_txt.setBorder(null);
        timeDueMinute_txt.setBounds(43,70,20,20);
        timeDueMinute_txt.setFont(InterBoldTen);
        timeDueMinute_txt.setText("MM");
        timeDueMinute_txt.setHorizontalAlignment(SwingConstants.CENTER);
        
        // BUTTONS
        JButton deleteButton = new JButton();
        deleteButton.addActionListener(this);
        deleteButton.setBounds(297,0,14,14);
        deleteButton.setBorder(null);
        deleteButton.setIcon(deleteClassUIimg);

        JButton editButton = new JButton(saveEditUIimg);
        editButton.setBounds(249,66,57,27);
        editButton.setOpaque(false);
        editButton.setBorder(null);
        editButton.setContentAreaFilled(false); 
        editButton.setRolloverIcon(saveEdit2UIimg);
        editButton.addActionListener(this);

        String middayNames[] = {"AM", "PM"};
        String assignmentTypes[] = {"Homework", "Test", "Exam", "Project", "Paper", "Presentation", "Other"};

        JComboBox amORpm = new JComboBox(middayNames); 
        JComboBox assignmentType = new JComboBox(assignmentTypes);
        amORpm.setBounds(71,66,55,28);
        assignmentType.setBounds(132,66,90,28);

        // all function inputs
        courseName_txt.setText(courseName);
        assignmentName_txt.setText(assignmentName);
        timeDueHour_txt.setText(hour);
        timeDueMinute_txt.setText(minute);
        assignmentType.setSelectedItem(assignmentTypeStr);


        newClass.putClientProperty("className", courseName_txt);
        newClass.putClientProperty("assignmentName", assignmentName_txt);
        newClass.putClientProperty("hourDue", timeDueHour_txt);
        newClass.putClientProperty("minuteDue", timeDueMinute_txt);
        newClass.putClientProperty("midday", amORpm);
        newClass.putClientProperty("asgnmtType", assignmentType);
        
        
        // importing 
        newClass.add(design1, new Integer(0));
        newClass.add(design2, new Integer(0));
        newClass.add(design3, new Integer(0));
        newClass.add(design4, new Integer(0));

        newClass.add(deleteButton, new Integer(2));
        newClass.add(editButton, new Integer(2));

        newClass.add(courseName_txt, new Integer(2));
        newClass.add(assignmentName_txt, new Integer(2));
        newClass.add(timeDue_txtDesign, new Integer(2));
        newClass.add(timeDueHour_txt, new Integer(2));
        newClass.add(timeDueMinute_txt, new Integer(2));

        newClass.add(amORpm, new Integer(2));
        newClass.add(assignmentType, new Integer(2));
        newClass.setLayout(null);

        p2.add(newClass, 0);
        p2.revalidate();
        p2.repaint();
    }
    
    public void actionPerformed(ActionEvent e){
        if (e.getSource() == monthMinus || e.getSource() == monthPlus) {
            if (e.getSource() == monthPlus) {
                currentMonthSelected++;
            } else {
                currentMonthSelected--;
            }
            if (currentMonthSelected > 12) {
                currentMonthSelected = 1;
                currentYearSelected++;
            }
            if (currentMonthSelected < 1) {
                currentMonthSelected = 12;
                currentYearSelected--;
            }
            data = generateMonth(currentYearSelected, currentMonthSelected);
            j.setModel(new DefaultTableModel(data, columnNames));
            cellColors.clear(); 
            loadCellColors();
            // our date 
            monthText.setText(months[currentMonthSelected - 1] + " " + currentYearSelected);

            int prevMonth = currentMonthSelected - 1;
            int nextMonth = currentMonthSelected + 1;

            if (prevMonth < 1) prevMonth = 12;
            if (nextMonth > 12) nextMonth = 1;

            monthMinusTXT.setText(months[prevMonth - 1]);
            monthPlusTXT.setText(months[nextMonth - 1]);
        }
        if (e.getSource() == addClassBtn) {
            JLayeredPane newClass = new JLayeredPane();
            newClass.setAlignmentX(Component.LEFT_ALIGNMENT);
            newClass.setMaximumSize(new Dimension(311, 76));
            newClass.setPreferredSize(new Dimension(311, 76));
            newClass.setBackground(new Color(238,238,238));

            JTextField textBox = new JTextField(16);
            textBox.setBounds(5,7,237,27);

            JButton saveButton = new JButton(saveClassUIimg);
            saveButton.putClientProperty("textbox", textBox);
            saveButton.addActionListener(this);
            saveButton.setBounds(248,7,57,27);
            saveButton.setOpaque(false);
            saveButton.setContentAreaFilled(false); 

            JButton deleteButton = new JButton();
            deleteButton.addActionListener(this);
            deleteButton.setBounds(297,62,14,14);
            deleteButton.setIcon(deleteClassUIimg);
            saveButton.putClientProperty("delete", deleteButton);

            newClass.add(textBox);
            newClass.add(saveButton);
            newClass.add(deleteButton);
            newClass.setLayout(null);

            p2.add(newClass, 0);
            p2.revalidate();
            p2.repaint();
        }
        if (e.getSource() instanceof JButton) {
            JButton btn = (JButton) e.getSource();
            if (saveClassUIimg.equals(btn.getIcon())) {
                JTextField linkedTextBox = (JTextField) btn.getClientProperty("textbox");
                JLayeredPane parentPanel = (JLayeredPane) btn.getParent();
                if (linkedTextBox != null) {
                    String enteredText = linkedTextBox.getText();
                    new dataEditor(formattedDate,"addCourse", enteredText, null,null);

                    JLabel classNameTxtLabel = new JLabel(enteredText);
                    JLabel semiColonSob = new JLabel(semiColonUIimg);
                    JButton addAssignmentBtn = new JButton(addAssignmentUIimg);
                    JButton deleteClassBtn = (JButton) btn.getClientProperty("delete");
                    JTextField assignmentTxTBox = new JTextField("Assignment Name",6);
                    
                    JTextField hourDueField = new JTextField(1);
                    JTextField minuteDueField = new JTextField(1);

                    String middayNames[] = {"AM", "PM"};
                    String assignmentTypes[] = {"Homework", "Test", "Exam", "Project", "Paper", "Presentation", "Other"};
                    
                    JComboBox amORpm = new JComboBox(middayNames); 
                    JComboBox assignmentType = new JComboBox(assignmentTypes);
                    amORpm.setBounds(205,37,55,25);
                    assignmentType.setBounds(5,67,255,25);

                    hourDueField.setBounds(157,37,20,25);
                    semiColonSob.setBounds(177 ,37,6,25);
                    minuteDueField.setBounds(183,37,20,25);

                    parentPanel.setMaximumSize(new Dimension(311, 100));
                    parentPanel.setPreferredSize(new Dimension(311, 100));

                    assignmentTxTBox.setBounds(5,37,150,25);
                    classNameTxtLabel.setBounds(5,7,237,27);
                    classNameTxtLabel.setFont(InterBoldSmall);

                    addAssignmentBtn.setBounds(272,61,25,25);
                    deleteClassBtn.setBounds(297,86,14,14);
                    addAssignmentBtn.addActionListener(this);

                    parentPanel.putClientProperty("className", classNameTxtLabel);
                    parentPanel.putClientProperty("assignmentName", assignmentTxTBox);

                    parentPanel.putClientProperty("hourDue", hourDueField);
                    parentPanel.putClientProperty("minuteDue", minuteDueField);
                    parentPanel.putClientProperty("midday", amORpm);
                    parentPanel.putClientProperty("asgnmtType", assignmentType);

                    parentPanel.add(assignmentTxTBox);
                    parentPanel.add(addAssignmentBtn);
                    parentPanel.add(amORpm);
                    parentPanel.add(assignmentType);
                    parentPanel.add(semiColonSob);
                    
                    parentPanel.add(classNameTxtLabel);
                    parentPanel.add(hourDueField);
                    parentPanel.add(minuteDueField);
                    parentPanel.remove(btn);
                    parentPanel.remove(linkedTextBox);
                    parentPanel.revalidate();
                    parentPanel.repaint();
                }
                return;
            }
            if (deleteClassUIimg.equals(btn.getIcon())) {
                JLayeredPane parentPanel = (JLayeredPane) btn.getParent();  
                Container container = parentPanel.getParent();
                JLabel classNameLbl = (JLabel) parentPanel.getClientProperty("className");
                if (classNameLbl != null) {
                    String courseName = classNameLbl.getText();
                    new dataEditor(formattedDate, "removeCourse", courseName, null,null);
                }
                container.remove(parentPanel);
                container.revalidate();
                container.repaint();
            }
            if (addAssignmentUIimg.equals(btn.getIcon()) || saveEditUIimg.equals(btn.getIcon())){
                JLayeredPane parentPanel = (JLayeredPane) btn.getParent();
                JLabel classNameLbl = (JLabel) parentPanel.getClientProperty("className");
                JTextField assignmentTxTBox = (JTextField) parentPanel.getClientProperty("assignmentName");
                JTextField hourDueFieldBox = (JTextField) parentPanel.getClientProperty("hourDue");
                JTextField minuteDueFieldBox = (JTextField) parentPanel.getClientProperty("minuteDue");
                JComboBox<String> middayChoice = (JComboBox<String>) parentPanel.getClientProperty("midday");
                JComboBox<String> assignmentTypeChoice = (JComboBox<String>) parentPanel.getClientProperty("asgnmtType");

                if (assignmentTxTBox != null && hourDueFieldBox != null){
                    String courseName = classNameLbl.getText();
                    String enteredAssignmentTxTBox = assignmentTxTBox.getText();
                    String enteredHourDueFieldBox = hourDueFieldBox.getText();
                    String enteredMinuteDueFieldBox = minuteDueFieldBox.getText();
                    String amORPmString = middayChoice.getItemAt(middayChoice.getSelectedIndex());
                    String asgmtTypeString = assignmentTypeChoice.getItemAt(assignmentTypeChoice.getSelectedIndex());

                    if (saveEditUIimg.equals(btn.getIcon())){
                        new dataEditor(formattedDate, "removeCourse", courseName, null,null);
                    }

                    if (!enteredAssignmentTxTBox.isEmpty() && !enteredHourDueFieldBox.isEmpty() && !enteredMinuteDueFieldBox.isEmpty()){
                        // TIME HANDLE
                        int hourNum = Integer.parseInt(enteredHourDueFieldBox);
                        String enteredTime = null;
                        if(hourNum > 9){
                            enteredTime = hourNum + ":" + enteredMinuteDueFieldBox;
                        } else {
                            enteredTime = "0" + hourNum + ":" + enteredMinuteDueFieldBox;
                        }
                        // UI
                        parentPanel.remove(btn);
                        JButton editButton = new JButton(editClassUIimg);
                        parentPanel.removeAll();
                        parentPanel.revalidate();
                        parentPanel.repaint();
                        String timeWeNeed;
                        int hour = Integer.parseInt(enteredHourDueFieldBox);
                        if(hour > 9){
                            timeWeNeed = hour + ":" + enteredMinuteDueFieldBox + " " + amORPmString;
                        } else {
                            timeWeNeed = "0" + hour + ":" + enteredMinuteDueFieldBox + " " + amORPmString;
                        }
                        
                        if (saveEditUIimg.equals(btn.getIcon())){
                            new dataEditor(formattedDate, "addCourse", courseName, null,null);
                        }
                        new dataEditor(formattedDate, "addAssignment", courseName,enteredAssignmentTxTBox, timeWeNeed);
                        new dataEditor(formattedDate, "addAssignmentType", courseName,enteredAssignmentTxTBox, asgmtTypeString); 
                        loadClassUI(parentPanel, courseName, enteredAssignmentTxTBox, timeWeNeed, asgmtTypeString);
                        parentPanel.revalidate();
                        parentPanel.repaint();
                    } else {
                        if(enteredAssignmentTxTBox.isEmpty()){
                            assignmentTxTBox.setBorder(lineBorder);
                        }
                        if(enteredHourDueFieldBox.isEmpty()){
                            hourDueFieldBox.setBorder(lineBorder);
                        }
                        if(enteredMinuteDueFieldBox.isEmpty()){
                            minuteDueFieldBox.setBorder(lineBorder);
                        }
                        parentPanel.revalidate();
                        parentPanel.repaint();
                    }
                } 
            }
            if (editClassUIimg.equals(btn.getIcon())){
                JLayeredPane parentPanel = (JLayeredPane) btn.getParent();
                JTextField assignmentTxTBox = (JTextField) parentPanel.getClientProperty("assignmentName");

                JLabel hour_lbl = (JLabel) parentPanel.getClientProperty("hourDue");
                JLabel minute_lbl = (JLabel) parentPanel.getClientProperty("minuteDue");
                JLabel amPM_lbl = (JLabel) parentPanel.getClientProperty("midday");

                JLabel assignmentTypeChoice = (JLabel) parentPanel.getClientProperty("asgnmtType");
                JLabel classNameLbl = (JLabel) parentPanel.getClientProperty("className");

                String courseName = classNameLbl.getText();
                String enteredAssignmentTxTBox = assignmentTxTBox.getText();
                
                String enteredHourDueFieldBox = hour_lbl.getText();
                String enteredMinuteDueFieldBox = minute_lbl.getText();

                System.out.println(courseName);
                System.out.println(enteredAssignmentTxTBox);
                System.out.println(enteredHourDueFieldBox);
                System.out.println(enteredMinuteDueFieldBox);
                String asgmtTypeString = assignmentTypeChoice.getText();
                parentPanel.removeAll();
                parentPanel.revalidate();
                parentPanel.repaint();
                loadEditClassUI(parentPanel,courseName,enteredAssignmentTxTBox, enteredHourDueFieldBox, enteredMinuteDueFieldBox,asgmtTypeString);

                parentPanel.revalidate();
                parentPanel.repaint();
            }
            if(turnINUIimg.equals(btn.getIcon())){
                JLayeredPane parentPanel = (JLayeredPane) btn.getParent();  
                Container container = parentPanel.getParent();
                JLabel classNameLbl = (JLabel) parentPanel.getClientProperty("className");

                ImageIcon gif = new ImageIcon(getClass().getResource("GIF/assignmentFinished.gif"));
                JLabel gifLbl = new JLabel(gif);
                gifLbl.setBounds(0, 0, gif.getIconWidth(), gif.getIconHeight());

                if (classNameLbl != null) {
                    String courseName = classNameLbl.getText();
                    new dataEditor(formattedDate, "removeCourse", courseName, null,null);
                }
                dogstat.addHeart();
                if (dogUIRef != null) {
                    dogUIRef.updateHearts();
                }


                container.remove(parentPanel);
                container.revalidate();
                container.repaint();
            }
        }
    }
    public void getFontsReady(){
        try {
            InterBold = Font.createFont(
                Font.TRUETYPE_FONT,
                getClass().getResourceAsStream("/Fonts/Inter_24pt-Regular.ttf")) 
                .deriveFont(32f);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(InterBold);

            InterBoldSmall = Font.createFont(
                Font.TRUETYPE_FONT,
                getClass().getResourceAsStream("/Fonts/Inter_24pt-Regular.ttf")) 
                .deriveFont(20f);
            ge.registerFont(InterBoldSmall);

            InterBoldTen = Font.createFont(
                Font.TRUETYPE_FONT,
                getClass().getResourceAsStream("/Fonts/Inter_24pt-Regular.ttf")) 
                .deriveFont(10f);
            ge.registerFont(InterBoldTen);

        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }
    }
    public static String[][] generateMonth(int year, int month) {
        String[][] calendar = new String[6][7];

        for (int r = 0; r < 6; r++)
            for (int c = 0; c < 7; c++)
                calendar[r][c] = "";

        YearMonth ym = YearMonth.of(year, month);
        int daysInMonth = ym.lengthOfMonth();
        LocalDate firstDay = ym.atDay(1);
        int start = firstDay.getDayOfWeek().getValue();

        start = (start % 7);

        int day = 1;
        int row = 0;    
        int col = start;

        while (day <= daysInMonth) {
            calendar[row][col] = String.valueOf(day);
            col++;
            if (col == 7) {
                col = 0;
                row++;
            }
            day++;
        }
        return calendar;
    }

public void loadCourses(String date) {
    if (p2 == null) {
        System.out.println("p2 is null — planner UI not opened yet");
        return;
    }
    JSONArray courses = editor.getDataForDate(date);
    if (courses == null || courses.isEmpty()) {
        System.out.println("No courses for this date");
        new dataEditor(date, "removeDate", null,null,null);
        f2.dispatchEvent(new WindowEvent(f2, WindowEvent.WINDOW_CLOSING));
        colorCell(row,col,Color.white);
        return;
    }
    for (Object o : courses) {
        JSONObject courseObj = (JSONObject) o;
        if (courseObj == null || courseObj.isEmpty()) continue;

        String courseName = (String) courseObj.keySet().iterator().next();
        JSONObject assignments = (JSONObject) courseObj.get(courseName);

        if (assignments == null || assignments.isEmpty()) {
            continue;
        }
        for (Object keyObj : assignments.keySet()) {
            String key = keyObj.toString();

            if (key.equals("Status") || key.equals("Assignment Type")) {
                continue;
            }

            String assignmentName = key;
            String dueTime = (String) assignments.get(key);

            if (dueTime == null) continue;

            JLayeredPane pane = new JLayeredPane();
            pane.setAlignmentX(Component.LEFT_ALIGNMENT);
            pane.setPreferredSize(new Dimension(311, 76));
            pane.setMaximumSize(new Dimension(311, 76));
            pane.setOpaque(true);
            pane.setBackground(new Color(238, 238, 238));

            loadClassUI(pane, courseName, assignmentName, dueTime, "Homework");
            p2.add(pane);
        }
    }

    p2.revalidate();
    p2.repaint();
}
    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        row = j.getSelectedRow();
        col = j.getSelectedColumn();
            
        Object value = j.getValueAt(row, col);

        if (value == null || value.toString().isEmpty()) {
            System.out.println("Empty cell!");
            return;
        }
        int dayWEGot = Integer.parseInt(value.toString());
        formattedDate = currentYearSelected + "-" + currentMonthSelected + "-" + dayWEGot; 
        
        assignmentPlannerUI(dayWEGot);
        
        if (editor.checkDateExists(formattedDate)) {
            loadCourses(formattedDate);
        } else{
            colorCell(row,col,new Color(109,172,255));
            new dataEditor(formattedDate, "addDate", null,null,null);  
        }
    }

    // This function lets us color the JTable
    public void colorCell(int row, int col, Color color) {
        cellColors.put(new Point(row, col), color);
        
        j.repaint();
    }
    // This function will help us get what row and column is the date we are trying to find its cell for
    public Point getCellForDay(int year, int month, int day) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate firstDay = ym.atDay(1);

        // Sunday = 0 ... Saturday = 6
        int startCol = firstDay.getDayOfWeek().getValue() % 7;

        int index = (day - 1) + startCol; // linear index
        int row = index / 7;
        int col = index % 7;
        pastRow = row;
        pastCol = col;

        return new Point(row, col);
    }
    public void loadCellColors() {
        java.util.List<String> allDates = editor.getAllDates();

        for (String date : allDates) {
            String[] parts = date.split("-");
            int y = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);
            int d = Integer.parseInt(parts[2]);

            // only color days from the currently displayed month
            if (y == currentYearSelected && m == currentMonthSelected) {
                Point cell = getCellForDay(y, m, d);
                colorCell(cell.x, cell.y, new Color(109, 172, 255));
            }
        }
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


}