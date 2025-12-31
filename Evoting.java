import intro.Intromessage;                              //javac intro\Intromessage.java Evoting.java 
                                                        //java Evoting
import javax.swing.*;                                   //javac -cp .;lib\jfreechart-1.5.6.jar intro\Intromessage.java Evoting.java
import java.awt.*;
import java.awt.event.*;                                 //java -cp .;lib\jfreechart-1.5.6.jar Evoting
import java.util.*;
import javax.swing.Box;
import javax.swing.Timer;
import javax.swing.border.LineBorder;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class Evoting {
    private static final Map<String, Integer> candidates = new LinkedHashMap<>();
    private static final Set<String> votedVoters = new HashSet<>();
    private final java.util.List<JRadioButton> candidateButtons = new ArrayList<>();

    private JFrame frame;
    private JTextField voterIdField;
    private ButtonGroup candidateGroup;
    private JLabel messageLabel;
    private JPanel candidatePanel;
    private JButton voteButton;
    private LocalTime startTime = LocalTime.of(12, 0);  // default 6:00 AM
    private LocalTime endTime   = LocalTime.of(23, 0);
    private JLabel clockLabel;

    public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> {
        new Intromessage().show();        // show welcome/instruction window first
        new Evoting().createAndShowGUI(); // then start main GUI
    });
   }

    // Show bar chart of results
    private void showResultsChart() {
     if (candidates.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "No candidates available.");
        return;
    }

    DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    for (Map.Entry<String, Integer> entry : candidates.entrySet()) {
        dataset.addValue(entry.getValue(), "Votes", entry.getKey());
    }

    JFreeChart barChart = ChartFactory.createBarChart(
            "Voting Results",
            "Candidate",
            "Votes",
            dataset
    );

    ChartPanel chartPanel = new ChartPanel(barChart);
    chartPanel.setPreferredSize(new Dimension(500, 300));

    JOptionPane.showMessageDialog(
            frame,
            chartPanel,
            "Results Chart",
            JOptionPane.PLAIN_MESSAGE
    );
}

    public void createAndShowGUI() {
        // Setup candidates
        candidates.put("Alice", 0);
        candidates.put("Bob", 0);
        candidates.put("Charlie", 0);
        candidates.put("Dave", 0);

        frame = new JFrame("E-Voting System ver 1.0.0");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 500);
        frame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // Add top clock display
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.insets = new Insets(10, 10, 10, 10);
        startClock();
        frame.add(clockLabel, gbc);

        // Voter ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        frame.add(new JLabel("Voter ID:"), gbc);

        voterIdField = new JTextField(20);
        voterIdField.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 1;
        frame.add(voterIdField, gbc);

        // Candidate options
        candidatePanel = new JPanel();
        candidatePanel.setLayout(new BoxLayout(candidatePanel, BoxLayout.Y_AXIS));
        candidatePanel.setBorder(BorderFactory.createTitledBorder("Select a Candidate"));
        candidatePanel.setPreferredSize(new Dimension(300, 200));

        candidateGroup = new ButtonGroup();
        for (String name : candidates.keySet()) {
            JRadioButton button = new JRadioButton(name);
            button.setActionCommand(name);
            candidateGroup.add(button);
            candidatePanel.add(button);
            candidateButtons.add(button);

             button.addActionListener(e -> {
        for (JRadioButton b : candidateButtons) {
            b.setForeground(b == button ? Color.BLUE : Color.BLACK);
              }});
        }

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        frame.add(candidatePanel, gbc);

        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setPreferredSize(new Dimension(600, 1)); // width, height
        separator.setForeground(Color.GRAY);

        gbc.gridy = 3;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        frame.add(separator, gbc);

        // Buttons: Vote, Show Results, Show Winner,Reset,Add a candidate
        
       JPanel votePanel = new JPanel();

       voteButton = new JButton("Vote");  // use the field, not a new local variable
       voteButton.setFont(new Font("Arial", Font.BOLD, 18));
       voteButton.setBorder(new LineBorder(Color.BLACK, 2));
       voteButton.setPreferredSize(new Dimension(100, 25));
       voteButton.setToolTipText("Vote candidate");

     voteButton.addActionListener(e -> {
       if (isVotingOpen()) {
        castVote();
       } else {
         JOptionPane.showMessageDialog(frame, "⛔ Voting is closed.");
      } 
    });

     votePanel.add(voteButton);

    gbc.gridy = 2;
    gbc.insets = new Insets(10, 10, 10, 10);
    frame.add(votePanel, gbc);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));

        JButton resultButton = new JButton("Show Results");
        resultButton.setBorder(new LineBorder(Color.BLACK, 2));
        resultButton.addActionListener(e -> {
             if (authenticateAdmin()) {
              showResults();
              } else {
        JOptionPane.showMessageDialog(frame, "Access Denied. Incorrect Password.");
          }
           });
        buttonPanel.add(resultButton);

        JButton chartButton = new JButton("📊 Show Graph");
        chartButton.setBorder(new LineBorder(Color.BLACK, 2));
        chartButton.setToolTipText("Graphical Visuals");
        chartButton.addActionListener(e -> {
          if (authenticateAdmin()) {
            showResultsChart();
        } else {
           JOptionPane.showMessageDialog(frame, "Access Denied. Incorrect Password.");
    }
});
buttonPanel.add(chartButton);
 
        JButton winnerButton = new JButton("Show Winner");
        winnerButton.setBorder(new LineBorder(Color.BLACK, 2));
        winnerButton.addActionListener(e -> {
           if (authenticateAdmin()) {
              showWinner();
           } else {
        JOptionPane.showMessageDialog(frame, "Access Denied. Incorrect Password.");
         }
         });
        buttonPanel.add(winnerButton);

        JButton resetButton = new JButton("Reset Voting");
         resetButton.setBorder(new LineBorder(Color.BLACK, 2));
         resetButton.setToolTipText("Reset all votes");
         resetButton.addActionListener(e -> {
         if (authenticateAdmin()) {
             resetVoting();
        } else {
        JOptionPane.showMessageDialog(frame, "Access Denied. Incorrect Password.");
        }
        });
        buttonPanel.add(resetButton);

        JButton addCandidateButton = new JButton("➕ Add Candidate");
        addCandidateButton.setBorder(new LineBorder(Color.BLACK, 2));
        addCandidateButton.addActionListener(e -> {
        if (authenticateAdmin()) {
           addCandidate();
         } else {
        JOptionPane.showMessageDialog(frame, "Access Denied. Incorrect Password.");
         }
        });
        buttonPanel.add(addCandidateButton);

        JButton removeCandidateButton = new JButton("🗑️ Remove Candidate");
        removeCandidateButton.setBorder(new LineBorder(Color.BLACK, 2));
        removeCandidateButton.addActionListener(e -> {
         if (authenticateAdmin()) {
        removeCandidate();
         } else {
        JOptionPane.showMessageDialog(frame, "Access Denied. Incorrect Password.");
         }
          });
        buttonPanel.add(removeCandidateButton);

        JButton setTimerButton = new JButton("⏰ Set Time");
        setTimerButton.setBorder(new LineBorder(Color.BLACK, 2));
        setTimerButton.setToolTipText("Set valid voting hours");
        setTimerButton.addActionListener(e -> {
        if (authenticateAdmin()) {
         String start = JOptionPane.showInputDialog(frame, "Enter start time (HH:mm)", startTime.toString());
         String end   = JOptionPane.showInputDialog(frame, "Enter end time (HH:mm)",   endTime.toString());
         try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
            startTime = LocalTime.parse(start, fmt);
            endTime   = LocalTime.parse(end,   fmt);
            updateVotingStatus();
            JOptionPane.showMessageDialog(frame, "Voting hours updated: " + startTime + " - " + endTime);
         } catch (Exception ex) {
             JOptionPane.showMessageDialog(frame, "Invalid time format. Use HH:mm (24-hour).");
         }
       }
    });
     buttonPanel.add(setTimerButton);


        gbc.gridy = 4;                                                    //THIS
        gbc.insets = new Insets(80, 10, 10, 10); // Push it down
        frame.add(buttonPanel, gbc);

        Font buttonFont = new Font("Arial", Font.BOLD, 14);
        voteButton.setFont(buttonFont);
        resultButton.setFont(buttonFont);
        winnerButton.setFont(buttonFont);

        gbc.gridy = 2;
        frame.add(buttonPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;                                                  //THIS
        gbc.gridwidth = 2;
        gbc.weighty = 1.0; // allows it to stretch
        gbc.fill = GridBagConstraints.VERTICAL;
        frame.add(Box.createVerticalStrut(50), gbc);

        // Message label
        messageLabel = new JLabel(" \uD83D\uDDF3\uFE0F Welcome to the E-Voting System", JLabel.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weighty = 0; // reset weight
        gbc.insets = new Insets(10, 10, 20, 10); // bottom space
        frame.add(messageLabel, gbc);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        JButton creditsButton = new JButton("[ i ]");
        creditsButton.setBorder(new LineBorder(Color.BLACK, 2));
        creditsButton.setFont(new Font("Arial", Font.PLAIN, 18));
        creditsButton.setToolTipText("More");

        creditsButton.addActionListener(e -> {
        JOptionPane.showMessageDialog(
         frame,
         "Electronic-Voting System\n" +
         "This is an electronic voting system developed by Debroop Bhowmik.\n" +
         "This was made as an individual project initiative to make a working Voting software\n" +
         "Registered and trademarked under the name of Debroop®. Licensing rights and terms & conditions apply\n" +
         "Year: 2025",
         "Credits",
        JOptionPane.INFORMATION_MESSAGE
       );
    });
    
    // Place button at bottom-right
    gbc.gridx = 1;
    gbc.gridy = 5;
    gbc.gridwidth = 1;
    gbc.anchor = GridBagConstraints.SOUTHEAST; // stick to bottom-right
    gbc.insets = new Insets(10, 10, 10, 10);
    frame.add(creditsButton, gbc);
    new javax.swing.Timer(10000, e -> updateVotingStatus()).start();
    updateVotingStatus();
    }

    private boolean authenticateAdmin() {
    JPasswordField pf = new JPasswordField();
    int okCxl = JOptionPane.showConfirmDialog(frame, pf, "Enter admin password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (okCxl == JOptionPane.OK_OPTION) {
        return "admin123".equals(new String(pf.getPassword()));
       }
    return false;
     }

    private void castVote() {
        String voterId = voterIdField.getText().trim();
        if (voterId.isEmpty()) {
            messageLabel.setText("Please enter your Voter ID.");
            return;
        }

        if (votedVoters.contains(voterId)) {
            messageLabel.setText("You have already voted!");
            return;
        }

        ButtonModel selected = candidateGroup.getSelection();
        if (selected == null) {
            messageLabel.setText("Please select a candidate.");
            return;
        }

        String candidate = selected.getActionCommand();
        candidates.put(candidate, candidates.get(candidate) + 1);
        votedVoters.add(voterId);
    
        candidateGroup.clearSelection();
        for (JRadioButton button : candidateButtons) {
         button.setForeground(Color.BLACK);
          }

        JOptionPane.showMessageDialog(frame, "✅ Vote cast for " + candidate + "!");
    }

     private void showResults() {
    String[] columnNames = {"Candidate", "Votes"};

    // Prepare table data
    Object[][] data = new Object[candidates.size()][2];
    int i = 0;
    for (Map.Entry<String, Integer> entry : candidates.entrySet()) {
        data[i][0] = entry.getKey();
        data[i][1] = entry.getValue();
        i++;
    }

    // Create table
    JTable table = new JTable(data, columnNames);
    table.setEnabled(false); // Make it non-editable
    table.setFont(new Font("Arial", Font.PLAIN, 14));
    table.setRowHeight(24);

    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(300, 150));

    // Show in dialog
    JOptionPane.showMessageDialog(frame, scrollPane, "Voting Results", JOptionPane.INFORMATION_MESSAGE);
}

     private void resetVoting() {
    int confirm = JOptionPane.showConfirmDialog(
        frame,
        "Are you sure you want to reset all votes?",
        "Confirm Reset",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        for (String candidate : candidates.keySet()) {
            candidates.put(candidate, 0);
        }
        votedVoters.clear();
        candidateGroup.clearSelection();
        for (JRadioButton button : candidateButtons) {
            button.setForeground(Color.BLACK); // Reset selection color
        }
        voterIdField.setText("");
        messageLabel.setText("All votes and voter history have been reset.");
    }
}


      private void addCandidate() {
    String name = JOptionPane.showInputDialog(frame, "Enter new candidate name:");
    if (name == null || name.trim().isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Invalid candidate name.");
        return;
    }
    name = name.trim();

    if (candidates.containsKey(name)) {
        JOptionPane.showMessageDialog(frame, "Candidate already exists.");
        return;
    }

    candidates.put(name, 0); // add to map

    // Create a new radio button for the candidate
    JRadioButton newButton = new JRadioButton(name);
    newButton.setActionCommand(name);
    candidateGroup.add(newButton);
    candidateButtons.add(newButton);

    newButton.addActionListener(e -> {
        for (JRadioButton b : candidateButtons) {
            b.setForeground(b == newButton ? Color.BLUE : Color.BLACK);
        }
    });

    // Add it to the candidate panel and refresh
     candidatePanel.add(newButton);
     candidatePanel.revalidate();
     candidatePanel.repaint();

    JOptionPane.showMessageDialog(frame, "Candidate \"" + name + "\" added.");
}

    private void removeCandidate() {
    if (candidates.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "No candidates to remove.");
        return;
    }

    String[] names = candidates.keySet().toArray(new String[0]);
    String nameToRemove = (String) JOptionPane.showInputDialog(
            frame,
            "Select candidate to remove:",
            "Remove Candidate",
            JOptionPane.PLAIN_MESSAGE,
            null,
            names,
            names[0]
    );

    if (nameToRemove == null) return;

    candidates.remove(nameToRemove);

    // Find and remove the corresponding radio button
    Iterator<JRadioButton> iterator = candidateButtons.iterator();
    while (iterator.hasNext()) {
        JRadioButton button = iterator.next();
        if (button.getActionCommand().equals(nameToRemove)) {
            candidateGroup.remove(button);
            candidatePanel.remove(button);
            iterator.remove();
            break;
        }
    }

    candidatePanel.revalidate();
    candidatePanel.repaint();

    JOptionPane.showMessageDialog(frame, "Candidate \"" + nameToRemove + "\" removed.");
}

    private boolean isVotingOpen() {
    LocalTime now = LocalTime.now();
    return !now.isBefore(startTime) && !now.isAfter(endTime);
}

    private void updateVotingStatus() {
       if (isVotingOpen()) {
        voteButton.setEnabled(true);
        messageLabel.setText("✅ Voting is OPEN (" + startTime + " - " + endTime + ")");
       } else {
        voteButton.setEnabled(false);
        messageLabel.setText("⛔ Voting is CLOSED (" + startTime + " - " + endTime + ")");
       }
    }  

     private void startClock() {
    clockLabel = new JLabel();
    clockLabel.setFont(new Font("Arial", Font.BOLD, 16));
    clockLabel.setHorizontalAlignment(SwingConstants.RIGHT);

    javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        clockLabel.setText(" ⏰ " + currentTime + " | Voting Hours: " + startTime + " - " + endTime);
    });
    timer.start();
    }


    private void showWinner() {
        int maxVotes = -1;
        String winner = "";
        boolean tie = false;

        for (Map.Entry<String, Integer> entry : candidates.entrySet()) {
            int votes = entry.getValue();
            if (votes > maxVotes) {
                maxVotes = votes;
                winner = entry.getKey();
                tie = false;
            } else if (votes == maxVotes) {
                tie = true;
            }
        }

        if (tie) {
            JOptionPane.showMessageDialog(frame, "It's a tie!");
        } else {
            JOptionPane.showMessageDialog(frame, "Winner: " + winner + " with " + maxVotes + " votes.");
        }
    }
}

