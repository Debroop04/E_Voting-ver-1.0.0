package intro;

import javax.swing.*;
import java.awt.*;

public class Intromessage {
    public void show() {
        String introText = """
        <html>
            <center>
                <h2 style="font-size: 18px;">🗳️ <b>Welcome to the E-Voting System</b></h2>
                <p style="font-family: Tahoma; font-size: 15px;">
                    Please read the following instructions carefully before proceeding:
                </p>
            </center>
            
            <h3 style="font-size: 16px;">🗳️ Voter Instructions</h3>
            <ul style="font-family: Tahoma; font-size: 14px;">
                <li>Each voter is allowed <b>only one vote</b>.</li>
                <li>Enter your <b>Voter ID</b> to cast your vote.</li>
                <li>Each voter can <b>only vote</b> (no access to admin functions).</li>
                <li>Select your preferred candidate from the list.</li>
            </ul>
            
            <h3 style="font-size: 16px;">🛠️ Admin Instructions</h3>
            <ul style="font-family: Tahoma; font-size: 14px;">
                <li>Admin access is required to view results and modify data.</li>
                <li>Admin access is validated through a secure <b>password</b>.</li>
            </ul>
            
            <center>
                <p style="font-size: 15px; font-weight: bold; color: green;">
                    ✅ Make your voice heard!
                </p>
            </center>
        </html>
        """;

        // Create text pane for HTML content
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setText(introText);
        textPane.setEditable(false);
        textPane.setCaretPosition(0); // Start at top
        textPane.setBorder(null);
        textPane.setBackground(new Color(245, 245, 245)); // Light background

        // Scrollable container
        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setPreferredSize(new Dimension(520, 380));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Show message dialog
        JOptionPane.showMessageDialog(
            null,
            scrollPane,
            "📜 Instructions",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}

