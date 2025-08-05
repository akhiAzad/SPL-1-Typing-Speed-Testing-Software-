import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.text.BreakIterator;
import java.util.Locale;
import java.util.Random;

public class TypingInterface extends JFrame implements ActionListener {
    private JButton banglaButton, englishButton, endButton;
    private JLabel banglaInstructionLabel, englishInstructionLabel, timerLabel;
    private javax.swing.Timer countdownTimer;
    private int timeLeft;
    private JTextArea typingArea;
    private String referenceText = "";
    private int wordCount;
    private int correctChars, totalTypedChars;
    private boolean isBanglaMode;

    // Predefined passages for Bangla and English
    private final String[] banglaPassages = {
            "কিন্তু গাছের এত উপরে থাকা আঙুরের থোকা গুলির সে কীভাবে নাগাল পাবে সেই নিয়ে ভাবতে শুরু করল । কিন্তু শিয়ালটি তার কোনও উপায়ই বার করতে পারল না। অবশেষে বিফল মনোরথ হয়ে সে সেই স্থান পরিত্যাগ করল।",
            "ফড়িংটি প্রতিদিনই পিঁপড়েকে বিরতি নিতে বলত কিন্তু পিঁপড়ে নিজের কাজ চালিয়ে যেত। শীঘ্রই, শীত এল। রাতে ঠান্ডার প্রকোপ বেড়ে যাওয়ার ফলে খুব কম প্রাণী বাইরে বের হত। ফড়িংটি খাদ্যাভাবে সব সময় কষ্টে দিন যাপন করত ।",
            "অবশেষে এক বৃদ্ধ ইঁদুর দাঁড়িয়ে বলল, “আমি একটা খুব ভালো উপায়ের কথা চিন্তা করেছি ।আমরা যদি বিড়ালটির গলায় ঘণ্টা বেঁধে দি তাহলে বিড়ালটা যে আসছে সেই ঘণ্টার শব্দ শুনেই পরিষ্কারভাবে বোঝা যাবে।”"
    };

    private final String[] englishPassages = {
            "You're a little scary sometimes, you know that? Brilliant... but scary. Do not pity the dead, Harry. Pity the living, and above all, those who live without love.",
            "Driven by hunger, a fox tried to reach some grapes hanging high on the vine but was unable to, although he leaped with all his strength. As he went away, the fox remarked 'Oh, you aren't even ripe yet! I don't need any sour grapes.",
            "A group of mice agree to attach a bell to a cat's neck to warn of its approach in the future, but they fail to find a volunteer to perform the job."
    };

    public TypingInterface() {
        setTitle("SpeedTest");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel instructionPanel = new JPanel(new GridLayout(1, 2));

        // Bangla Instruction Label
        banglaInstructionLabel = new JLabel("<html><h3 style='text-align:center;'>Bangla Typing Instructions:</h3>"
                                            + "<ul style='text-align:left;'>"
                                            + "<li>Ensure your keyboard is set to Bangla layout.</li>"
                                            + "<li>Use Bangla characters as per your keyboard mapping.</li>"
                                            + "<li>If using an IME, activate it before typing.</li>"
                                            + "</ul></html>");
        banglaInstructionLabel.setVerticalAlignment(SwingConstants.TOP);

        // English Instruction Label
        englishInstructionLabel = new JLabel("<html><h3 style='text-align:center;'>English Typing Instructions:</h3>"
                                             + "<ul style='text-align:left;'>"
                                             + "<li>Use the standard QWERTY layout for typing.</li>"
                                             + "<li>Type directly in the text area for English.</li>"
                                             + "<li>Use punctuation keys for correct writing.</li>"
                                             + "</ul></html>");
        englishInstructionLabel.setVerticalAlignment(SwingConstants.TOP);

        instructionPanel.add(banglaInstructionLabel);
        instructionPanel.add(englishInstructionLabel);

        add(instructionPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2));
        banglaButton = new JButton("Bangla Typing");
        englishButton = new JButton("English Typing");
        banglaButton.addActionListener(this);
        englishButton.addActionListener(this);
        buttonPanel.add(banglaButton);
        buttonPanel.add(englishButton);

        add(buttonPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);

        setVisible(true);
    }

    private void startCountdown(int seconds) {
        timeLeft = seconds;
        countdownTimer = new javax.swing.Timer(1000, e -> {
            if (timeLeft > 0) {
                timeLeft--;
                int minutes = timeLeft / 60;
                int seconds1 = timeLeft % 60;
                timerLabel.setText(String.format("Time Left: %d:%02d", minutes, seconds1));
            } else {
                countdownTimer.stop();
                timerLabel.setText("Time's up!");
                endTypingTest();
            }
        });
        countdownTimer.start();
    }

    private void showTypingStatistics() {
        double timeTakenInMinutes = (120 - timeLeft) / 60.0;
        if (timeTakenInMinutes == 0) {
            timeTakenInMinutes = 1.0; // Prevent division by zero
        }
        double wpm = (wordCount / timeTakenInMinutes);
        double accuracy = totalTypedChars > 0 ? ((double) correctChars / totalTypedChars * 100) : 0.0;
        JOptionPane.showMessageDialog(TypingInterface.this,
                String.format("Your WPM: %.2f\nYour Accuracy: %.2f%%", wpm, accuracy));
    }

    private void updateTypingStatistics(String typedText) {
        String[] words = typedText.trim().split("\\s+");
        wordCount = words.length;
        totalTypedChars = getGraphemeCount(typedText);
        correctChars = getCorrectGraphemeCount(typedText);
    }

    private int getGraphemeCount(String text) {
        BreakIterator iterator = BreakIterator.getCharacterInstance(isBanglaMode ? new Locale("bn") : Locale.ENGLISH);
        iterator.setText(text);
        int count = 0;
        int start = iterator.first();
        while (iterator.next() != BreakIterator.DONE) {
            count++;
        }
        return count;
    }

    private int getCorrectGraphemeCount(String typedText) {
        BreakIterator refIterator = BreakIterator.getCharacterInstance(isBanglaMode ? new Locale("bn") : Locale.ENGLISH);
        BreakIterator typedIterator = BreakIterator.getCharacterInstance(isBanglaMode ? new Locale("bn") : Locale.ENGLISH);

        refIterator.setText(referenceText);
        typedIterator.setText(typedText);

        int refStart = refIterator.first();
        int typedStart = typedIterator.first();
        int correctCount = 0;

        while (refStart != BreakIterator.DONE && typedStart != BreakIterator.DONE) {
            int refEnd = refIterator.next();
            int typedEnd = typedIterator.next();

            if (refEnd == BreakIterator.DONE || typedEnd == BreakIterator.DONE) {
                break;
            }

            String refGrapheme = referenceText.substring(refStart, refEnd);
            String typedGrapheme = typedText.substring(typedStart, typedEnd);

            if (refGrapheme.equals(typedGrapheme)) {
                correctCount++;
            }

            refStart = refEnd;
            typedStart = typedEnd;
        }

        return correctCount;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == banglaButton) {
            dispose();
            isBanglaMode = true;
            createTypingFrame("Bangla Typing Mode", true);
        } else if (e.getSource() == englishButton) {
            dispose();
            isBanglaMode = false;
            createTypingFrame("English Typing Mode", false);
        }
    }

    private void createTypingFrame(String title, boolean isBangla) {
        JFrame typingFrame = new JFrame(title);
        typingFrame.setSize(600, 400);
        typingFrame.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        typingFrame.setLayout(new BorderLayout());

        JTextArea nonEditableArea = new JTextArea();
        typingArea = new JTextArea();

        nonEditableArea.setEditable(false);
        typingArea.setEditable(true);

        nonEditableArea.setLineWrap(true);
        nonEditableArea.setWrapStyleWord(true);
        typingArea.setLineWrap(true);
        typingArea.setWrapStyleWord(true);

        JScrollPane nonEditableScroll = new JScrollPane(nonEditableArea);
        JScrollPane typingScroll = new JScrollPane(typingArea);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, nonEditableScroll, typingScroll);
        splitPane.setDividerLocation(150);
        typingFrame.add(splitPane, BorderLayout.CENTER);

        if (isBangla) {
            referenceText = getRandomPassage(banglaPassages);

            // Bangla font
            try {
                Font kalpurushFont = Font.createFont(Font.TRUETYPE_FONT, new File("Kalpurush.ttf")).deriveFont(18f);
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                ge.registerFont(kalpurushFont);
                nonEditableArea.setFont(kalpurushFont);
                typingArea.setFont(kalpurushFont);
            } catch (FontFormatException | IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Bangla font could not be loaded. Please ensure Kalpurush.ttf is in the correct location.");
            }
        } else {
            referenceText = getRandomPassage(englishPassages);
            Font englishFont = new Font("Arial", Font.PLAIN, 18);
            nonEditableArea.setFont(englishFont);
            typingArea.setFont(englishFont);
        }

        nonEditableArea.setText(referenceText);

        // Start the timer when the user starts typing
        typingArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (countdownTimer == null) {
                    startCountdown(120); // Start countdown for 2 minutes (120 seconds)
                }
            }
        });

        // Add DocumentListener to apply highlighting after text changes
        typingArea.getDocument().addDocumentListener(new DocumentListener() {
            private boolean isComposing = false;

            @Override
            public void insertUpdate(DocumentEvent e) {
                handleTextChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                handleTextChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Not needed for plain text components
            }

            private void handleTextChanged() {
                if (!isComposing) {
                    SwingUtilities.invokeLater(() -> {
                        highlightText();
                        String typedText = typingArea.getText();
                        updateTypingStatistics(typedText);
                    });
                }
            }
        });

        // Handle composition status using InputMethodListener
        typingArea.addInputMethodListener(new InputMethodListener() {
            @Override
            public void inputMethodTextChanged(InputMethodEvent event) {
                isComposing = event.getCommittedCharacterCount() < event.getText().getEndIndex() - event.getText().getBeginIndex();
            }

            @Override
            public void caretPositionChanged(InputMethodEvent event) {
                // Do nothing
            }

            private boolean isComposing = false;
        });

        timerLabel = new JLabel("Time Left: 2:00");
        typingFrame.add(timerLabel, BorderLayout.NORTH);

        endButton = new JButton("End Test");
        endButton.addActionListener(e -> endTypingTest());
        typingFrame.add(endButton, BorderLayout.SOUTH);

        typingFrame.setLocationRelativeTo(null);

        typingFrame.setVisible(true);
    }

    private void highlightText() {
        // Remove previous highlights
        Highlighter highlighter = typingArea.getHighlighter();
        highlighter.removeAllHighlights();

        String typedText = typingArea.getText();
        String reference = referenceText;

        BreakIterator refIterator = BreakIterator.getCharacterInstance(isBanglaMode ? new Locale("bn") : Locale.ENGLISH);
        BreakIterator typedIterator = BreakIterator.getCharacterInstance(isBanglaMode ? new Locale("bn") : Locale.ENGLISH);

        refIterator.setText(reference);
        typedIterator.setText(typedText);

        int refStart = refIterator.first();
        int typedStart = typedIterator.first();
        int pos = 0;

        while (refStart != BreakIterator.DONE && typedStart != BreakIterator.DONE) {
            int refEnd = refIterator.next();
            int typedEnd = typedIterator.next();

            if (refEnd == BreakIterator.DONE || typedEnd == BreakIterator.DONE) {
                break;
            }

            String refGrapheme = reference.substring(refStart, refEnd);
            String typedGrapheme = typedText.substring(typedStart, typedEnd);

            try {
                if (refGrapheme.equals(typedGrapheme)) {
                    // Correct character
                    highlighter.addHighlight(typedStart, typedEnd, new DefaultHighlighter.DefaultHighlightPainter(Color.GREEN));
                } else {
                    // Incorrect character
                    highlighter.addHighlight(typedStart, typedEnd, new DefaultHighlighter.DefaultHighlightPainter(Color.RED));
                }
            } catch (BadLocationException e) {
                e.printStackTrace();
            }

            refStart = refEnd;
            typedStart = typedEnd;
        }

        // Highlight remaining typed graphemes as incorrect
        while (typedStart != BreakIterator.DONE && typedStart < typedText.length()) {
            int typedEnd = typedIterator.next();

            if (typedEnd == BreakIterator.DONE) {
                typedEnd = typedText.length();
            }

            try {
                // Incorrect character
                highlighter.addHighlight(typedStart, typedEnd, new DefaultHighlighter.DefaultHighlightPainter(Color.RED));
            } catch (BadLocationException e) {
                e.printStackTrace();
            }

            typedStart = typedEnd;
        }
    }

    private String getRandomPassage(String[] passages) {
        Random random = new Random();
        return passages[random.nextInt(passages.length)];
    }

    private void endTypingTest() {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        typingArea.setEditable(false);

        String typedText = typingArea.getText();
        updateTypingStatistics(typedText);
        showTypingStatistics();

        // Optionally, show the comparison between the reference and typed text
        showTextComparison();
    }

    private void showTextComparison() {
        JTextArea comparisonArea = new JTextArea();
        comparisonArea.setEditable(false);
        comparisonArea.setLineWrap(true);
        comparisonArea.setWrapStyleWord(true);

        StringBuilder sb = new StringBuilder();
        sb.append("Reference Text:\n").append(referenceText).append("\n\n");
        sb.append("Your Typed Text:\n").append(typingArea.getText()).append("\n\n");

        comparisonArea.setText(sb.toString());

        if (isBanglaMode) {
            try {
                Font kalpurushFont = Font.createFont(Font.TRUETYPE_FONT, new File("Kalpurush.ttf")).deriveFont(16f);
                comparisonArea.setFont(kalpurushFont);
            } catch (FontFormatException | IOException ex) {
                ex.printStackTrace();
            }
        } else {
            comparisonArea.setFont(new Font("Arial", Font.PLAIN, 16));
        }

        JScrollPane scrollPane = new JScrollPane(comparisonArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(null, scrollPane, "Text Comparison", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        // Ensure UTF-8 encoding
        System.setProperty("file.encoding", "UTF-8");
        SwingUtilities.invokeLater(TypingInterface::new);
    }
}
