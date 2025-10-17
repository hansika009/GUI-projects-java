import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class QuizMaster {

    private JFrame frame;
    private JLabel questionLabel;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionsGroup;
    private JButton nextButton;

    private int currentQuestionIndex = 0;
    private int score = 0;

    // A simple data structure to hold our quiz questions, options, and the correct answer.
    private final String[][] quizData = {
        {"What is the parent class of all classes in Java?", "Object", "Parent", "Main", "Super", "Object"},
        {"Which keyword is used to prevent a method from being overridden?", "static", "private", "final", "abstract", "final"},
        {"What is the size of an int variable in Java?", "8 bits", "16 bits", "32 bits", "64 bits", "32 bits"},
        {"Which of these is NOT a Java keyword?", "try", "volatile", "instanceof", "unify", "unify"},
        {"What does 'JVM' stand for?", "Java Very Mighty", "Java Virtual Machine", "Java Viral Method", "Java Verified Module", "Java Virtual Machine"}
    };

    public QuizMaster() {
        // Set up the main frame
        frame = new JFrame("Java Quiz Master");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 350);
        frame.setLayout(new BorderLayout(20, 20));
        frame.setLocationRelativeTo(null); // Center the window

        // --- UI Components ---
        
        // Question Panel
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));
        questionLabel = new JLabel("Question will appear here.");
        questionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        questionPanel.add(questionLabel, BorderLayout.CENTER);
        
        // Options Panel
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        optionButtons = new JRadioButton[4];
        optionsGroup = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton("Option " + (i + 1));
            optionButtons[i].setFont(new Font("Arial", Font.PLAIN, 14));
            optionsGroup.add(optionButtons[i]);
            optionsPanel.add(optionButtons[i]);
        }
        
        // Controls Panel
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        controlsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        nextButton = new JButton("Next Question");
        controlsPanel.add(nextButton);
        
        // Add components to the frame
        frame.add(questionPanel, BorderLayout.NORTH);
        frame.add(optionsPanel, BorderLayout.CENTER);
        frame.add(controlsPanel, BorderLayout.SOUTH);

        // --- Action Listener ---
        nextButton.addActionListener(new NextButtonListener());

        // Load the first question and make the frame visible
        loadQuestion(currentQuestionIndex);
        frame.setVisible(true);
    }

    private void loadQuestion(int index) {
        if (index < quizData.length) {
            optionsGroup.clearSelection(); // Clear previous selection
            questionLabel.setText("Q" + (index + 1) + ": " + quizData[index][0]);
            for (int i = 0; i < 4; i++) {
                optionButtons[i].setText(quizData[index][i + 1]);
                optionButtons[i].setEnabled(true);
            }
            nextButton.setText("Next Question");
        } else {
            // End of the quiz
            showResults();
        }
    }

    private void checkAnswer() {
        String selectedAnswer = "";
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                selectedAnswer = optionButtons[i].getText();
                break;
            }
        }
        // The correct answer is the 6th element in the inner array
        String correctAnswer = quizData[currentQuestionIndex][5];
        if (selectedAnswer.equals(correctAnswer)) {
            score++;
        }
    }
    
    private void showResults() {
        questionLabel.setText("Quiz Finished! Here are your results:");
        for (JRadioButton button : optionButtons) {
            button.setVisible(false);
        }
        
        double percentage = ((double) score / quizData.length) * 100;
        JOptionPane.showMessageDialog(frame, 
            String.format("You scored %d out of %d.\nYour percentage is %.2f%%.", score, quizData.length, percentage),
            "Quiz Results", 
            JOptionPane.INFORMATION_MESSAGE);
            
        nextButton.setText("Restart Quiz");
        currentQuestionIndex = -1; // Special state to indicate quiz is over and can be restarted
        score = 0;
    }

    private class NextButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // If the quiz is over and user clicks "Restart"
            if (currentQuestionIndex == -1) {
                 for (JRadioButton button : optionButtons) {
                    button.setVisible(true); // Make options visible again
                 }
                currentQuestionIndex = 0;
                loadQuestion(currentQuestionIndex);
                return;
            }

            // Check if an option was selected before proceeding
            if (optionsGroup.getSelection() == null) {
                JOptionPane.showMessageDialog(frame, "Please select an answer.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            checkAnswer();
            currentQuestionIndex++;
            loadQuestion(currentQuestionIndex);
        }
    }

    public static void main(String[] args) {
        // Run the quiz on the Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(QuizMaster::new);
    }
}

