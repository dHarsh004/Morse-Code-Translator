import javax.sound.sampled.LineUnavailableException;
import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;

public class MorseCodeTranslatorGUI extends JFrame implements KeyListener {

    // Handles the logic of converting text to Morse code
    private MorseCodeController morseController;

    // Text areas for input (normal text) and output (Morse code)
    private JTextArea textInputArea, morseOutputArea;

    // Shows how many characters have been typed
    private JLabel charCountLabel;

    public MorseCodeTranslatorGUI() {
        super("Morse Code Translator");

        // Set up the main window
        setSize(580, 800);
        setResizable(false);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(45, 86, 104)); // Softer blue tone
        setLocationRelativeTo(null); // Center window on screen

        morseController = new MorseCodeController();
        createUI();
    }

    private void createUI() {
        // Title Label
        JLabel titleLabel = new JLabel("Morse Code Translator", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(0, 10, 580, 40);

        // Label for text input
        JLabel textLabel = new JLabel("Text:");
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        textLabel.setForeground(Color.WHITE);
        textLabel.setBounds(20, 60, 200, 30);

        // Input area for normal text
        textInputArea = new JTextArea();
        textInputArea.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        textInputArea.setLineWrap(true);
        textInputArea.setWrapStyleWord(true);
        textInputArea.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        textInputArea.addKeyListener(this); // Detect typing
        textInputArea.setToolTipText("Type your text here to convert to Morse code");

        // Highlight border when focused
        textInputArea.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                textInputArea.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 3));
            }

            public void focusLost(FocusEvent e) {
                textInputArea.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            }
        });

        JScrollPane textScroll = new JScrollPane(textInputArea);
        textScroll.setBounds(20, 92, 524, 200);

        // Character counter
        charCountLabel = new JLabel("Characters: 0");
        charCountLabel.setForeground(Color.LIGHT_GRAY);
        charCountLabel.setBounds(420, 60, 150, 30);

        // Label for Morse code output
        JLabel morseLabel = new JLabel("Morse Code:");
        morseLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        morseLabel.setForeground(Color.WHITE);
        morseLabel.setBounds(20, 300, 200, 30);

        // Output area for Morse code
        morseOutputArea = new JTextArea();
        morseOutputArea.setFont(new Font("Consolas", Font.PLAIN, 18));
        morseOutputArea.setEditable(false);
        morseOutputArea.setLineWrap(true);
        morseOutputArea.setWrapStyleWord(true);
        morseOutputArea.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        morseOutputArea.setToolTipText("Your translated Morse code will appear here");

        JScrollPane morseScroll = new JScrollPane(morseOutputArea);
        morseScroll.setBounds(20, 332, 524, 200);

        // Buttons
        JButton playButton = createButton("Play Sound", new Color(60, 179, 113), Color.WHITE);
        playButton.setBounds(90, 560, 130, 40);
        playButton.setToolTipText("Play Morse code as sound");
        playButton.addActionListener(e -> {
            playButton.setEnabled(false);
            new Thread(() -> {
                try {
                    String[] morseMessage = morseOutputArea.getText().split(" ");
                    morseController.playSound(morseMessage);
                } catch (LineUnavailableException | InterruptedException ex) {
                    ex.printStackTrace();
                } finally {
                    playButton.setEnabled(true);
                }
            }).start();
        });

        JButton clearButton = createButton("Clear", new Color(255, 99, 71), Color.WHITE);
        clearButton.setBounds(240, 560, 100, 40);
        clearButton.addActionListener(e -> {
            textInputArea.setText("");
            morseOutputArea.setText("");
            charCountLabel.setText("Characters: 0");
        });

        JButton copyButton = createButton("Copy", new Color(255, 215, 0), Color.BLACK);
        copyButton.setBounds(360, 560, 100, 40);
        copyButton.addActionListener(e -> {
            StringSelection selection = new StringSelection(morseOutputArea.getText());
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            JOptionPane.showMessageDialog(this, "Morse code copied to clipboard!");
        });

        // Add everything to the frame
        add(titleLabel);
        add(textLabel);
        add(textScroll);
        add(charCountLabel);
        add(morseLabel);
        add(morseScroll);
        add(playButton);
        add(clearButton);
        add(copyButton);
    }

    // Helper method to create a nice-looking button
    private JButton createButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Simple hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() != KeyEvent.VK_SHIFT) { // Avoid triggering on Shift key
            String inputText = textInputArea.getText();
            morseOutputArea.setText(morseController.translateToMorse(inputText));
            charCountLabel.setText("Characters: " + inputText.length());
        }
    }
}
