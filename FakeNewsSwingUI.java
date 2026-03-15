package fakenews;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
public class FakeNewsSwingUI {

    JFrame frame;
    JPanel inputPanel;
    JLabel resultLabel;

    // ===== NEW GLOBAL VARIABLES =====
    JTextArea explanationArea;
    JProgressBar confidenceBar;

    Stack<String> historyStack = new Stack<>();
    ArrayList<String> historyList = new ArrayList<>();

    public FakeNewsSwingUI() {

        frame = new JFrame("Fake News Detection System");
        frame.setSize(750, 550);
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ===== HEADER =====
        JLabel title = new JLabel("Advanced Fake News Detection + AI Image Checker", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setBorder(BorderFactory.createEmptyBorder(20,10,20,10));
        frame.add(title, BorderLayout.NORTH);

        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton textBtn = new JButton("Check Text");
        JButton urlBtn = new JButton("Check URL");
        JButton imageBtn = new JButton("Check Image");
        JButton historyBtn = new JButton("View History");

        Dimension size = new Dimension(160,60);
        textBtn.setPreferredSize(size);
        urlBtn.setPreferredSize(size);
        imageBtn.setPreferredSize(size);
        historyBtn.setPreferredSize(size);

        buttonPanel.add(textBtn);
        buttonPanel.add(urlBtn);
        buttonPanel.add(imageBtn);
        buttonPanel.add(historyBtn);

        // ===== CENTER PANEL =====
        JPanel centerPanel = new JPanel(new BorderLayout());

        inputPanel = new JPanel();
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20,40,20,40));

        centerPanel.add(buttonPanel, BorderLayout.NORTH);
        centerPanel.add(inputPanel, BorderLayout.CENTER);

        frame.add(centerPanel, BorderLayout.CENTER);

        // ===== RESULT =====
        resultLabel = new JLabel("", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 22));
        resultLabel.setOpaque(true);
        resultLabel.setPreferredSize(new Dimension(600,50));
        frame.add(resultLabel, BorderLayout.SOUTH);

        // ===== CONFIDENCE BAR =====
        confidenceBar = new JProgressBar(0,100);
        confidenceBar.setStringPainted(true);
        frame.add(confidenceBar, BorderLayout.WEST);

        // ===== EXPLANATION AREA =====
        explanationArea = new JTextArea(6,25);
        explanationArea.setEditable(false);
        explanationArea.setBorder(
            BorderFactory.createTitledBorder("Explanation")
        );
        frame.add(new JScrollPane(explanationArea), BorderLayout.EAST);

        // ===== BUTTON ACTIONS =====
        textBtn.addActionListener(e -> showText());
        urlBtn.addActionListener(e -> showURL());
        imageBtn.addActionListener(e -> showImage());

        historyBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                frame,
                historyList.isEmpty() ? "No history yet" : String.join("\n", historyList),
                "Detection History",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        frame.setVisible(true);
    }

    // ===== TEXT =====
    void showText() {
        inputPanel.removeAll();

        JTextArea area = new JTextArea(5,30);
        JScrollPane scroll = new JScrollPane(area);
        JButton submit = new JButton("Submit");

        submit.addActionListener(e -> {
            String text = area.getText();
            String[] words = text.split(" ");

            int score = KeywordChecker.checkKeywords(words)
                      + EmotionAnalyzer.emotionScore(words);

            boolean fake = score > 3;
            showResult(fake);

            confidenceBar.setValue(Math.min(100, score * 15));
            confidenceBar.setForeground(fake ? Color.RED : Color.GREEN);

            explanationArea.setText("");
            for(String r : ResultExplanation.explainText(text)) {
                explanationArea.append("• " + r + "\n");
            }

            historyList.add("TEXT : " + (fake ? "FAKE" : "REAL"));
        });

        inputPanel.add(scroll);
        inputPanel.add(submit);
        refresh();
    }

    // ===== URL =====
    void showURL() {
        inputPanel.removeAll();

        JTextField urlField = new JTextField(30);
        JButton submit = new JButton("Submit");

        submit.addActionListener(e -> {
            boolean fake = URLChecker.checkURL(urlField.getText()) > 2;
            showResult(fake);

            confidenceBar.setValue(fake ? 80 : 30);
            confidenceBar.setForeground(fake ? Color.RED : Color.GREEN);

            explanationArea.setText(fake ?
                "• Suspicious website detected" :
                "• Trusted website");

            historyList.add("URL : " + (fake ? "FAKE" : "REAL"));
        });

        inputPanel.add(urlField);
        inputPanel.add(submit);
        refresh();
    }

    // ===== IMAGE =====
    void showImage() {
        inputPanel.removeAll();

        JButton choose = new JButton("Choose Image");
        JLabel name = new JLabel("No file chosen");
        JButton submit = new JButton("Submit");

        final File[] selectedFile = {null}; // selected image store karne ke liye

        choose.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if(fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                selectedFile[0] = fc.getSelectedFile();
                name.setText(selectedFile[0].getName());
            }
        });

        
        submit.addActionListener(e -> {
            if (selectedFile[0] == null) {
                // No pop-up, treat as FAKE IMAGE
                showResult(true, "IMAGE");
                confidenceBar.setValue(90);
                confidenceBar.setForeground(Color.RED);
                explanationArea.setText("• No image selected / Invalid image file");
                historyList.add("IMAGE : FAKE");
                return;
            }

            boolean fake;
            int width = 0, height = 0;

            try {
                BufferedImage img = ImageIO.read(selectedFile[0]);

                if (img == null) {
                    // ImageIO failed to read → treat as FAKE
                    fake = true;
                } else {
                    width = img.getWidth();
                    height = img.getHeight();
                    fake = ImageAnalyzer.isAIGenerated(width, height);
                }

            } catch (Exception ex) {
                // Any exception → treat as FAKE
                fake = true;
            }

            // Show result
            showResult(fake, "IMAGE");

            // Confidence bar
            confidenceBar.setValue(fake ? 90 : 25);
            confidenceBar.setForeground(fake ? Color.RED : Color.GREEN);

            // Explanation
            explanationArea.setText(
                (width > 0 && height > 0
                    ? "• Image width: " + width + "\n• Image height: " + height + "\n"
                    : "") +
                (fake
                    ? "• AI-generated / Invalid image suspected"
                    : "• Natural image detected")
            );

            // Add to history
            historyList.add("IMAGE : " + (fake ? "FAKE" : "REAL"));
        });



        inputPanel.add(choose);
        inputPanel.add(name);
        inputPanel.add(submit);
        refresh();
    }


    // ===== RESULT =====
    void showResult(boolean fake) {
        if(fake) {
            resultLabel.setText("❌ FAKE NEWS");
            resultLabel.setBackground(Color.RED);
        } else {
            resultLabel.setText("✅ REAL NEWS");
            resultLabel.setBackground(Color.GREEN.darker());
        }
        resultLabel.setForeground(Color.WHITE);
    }
 // ================= RESULT DISPLAY METHOD =================
 // This method displays the final result based on type (NEWS / IMAGE)
 void showResult(boolean fake, String type) {

     if (fake) {
         // If content is fake
         resultLabel.setText("❌ FAKE " + type);
         resultLabel.setBackground(Color.RED);
     } else {
         // If content is real
         resultLabel.setText("✅ REAL " + type);
         resultLabel.setBackground(Color.GREEN.darker());
     }

     // Text color for better visibility
     resultLabel.setForeground(Color.WHITE);
 }


    void refresh() {
        inputPanel.revalidate();
        inputPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FakeNewsSwingUI::new);
    }
}
