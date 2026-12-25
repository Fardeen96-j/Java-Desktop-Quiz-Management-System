import javax.swing.*;
        import java.awt.*;
        import java.awt.event.ActionEvent;
        import java.awt.event.ActionListener;
        import java.sql.*;

public class QuizWindow extends JFrame {
    private JTextArea questionTextArea;
    private JRadioButton optionARadioButton, optionBRadioButton, optionCRadioButton, optionDRadioButton;
    private ButtonGroup optionGroup;
    private JButton nextButton;

    private Connection connection;
    private Statement statement;
    private ResultSet resultSet;

    private int currentQuestion = 0;
    private int score = 0;

    public String endScoreUserName;
    String CurrentUser;


    public QuizWindow(String username) {
        setTitle("Question Window");
        this.CurrentUser = username;
        System.out.println(currentQuestion);
        initializeDatabase();
        endScoreUserName = username;

        //setSize(500, 300);
        setBounds(600, 600, 950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        placeComponents(panel);
        add(panel);

        loadNextQuestion(); // Load the first question
        setLocationRelativeTo(null); // Center the frame on the screen
        setVisible(true);
    }

    private void initializeDatabase() {

        String jdbcUrl = "jdbc:mysql://localhost:3306/quizdb";
        String dbUser = "root";
        String dbPassword = "HelloWorld+1";

        try {
            connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
            statement = connection.createStatement();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error connecting to the database.");
            System.exit(1);
        }
    }

    private void placeComponents(JPanel panel) {
        panel.setLayout(new BorderLayout());

        questionTextArea = new JTextArea(); // Question Text Area Lable Name is:- questionTextArea
        Font questionFont = new Font("Arial",Font.BOLD,25);
        questionTextArea.setBackground(Color.darkGray);
        questionTextArea.setForeground(Color.white);
        questionTextArea.setFont(questionFont);
        questionTextArea.setBounds(100,100,100,100);
        questionTextArea.setEditable(false);
        optionARadioButton = new JRadioButton("A");
        optionBRadioButton = new JRadioButton("B");
        optionCRadioButton = new JRadioButton("C");
        optionDRadioButton = new JRadioButton("D");
        optionGroup = new ButtonGroup();
        optionGroup.add(optionARadioButton);
        optionGroup.add(optionBRadioButton);
        optionGroup.add(optionCRadioButton);
        optionGroup.add(optionDRadioButton);
        Font optionRadioFont = new Font("Arial",Font.BOLD,25);
        optionARadioButton.setFont(optionRadioFont);
        optionARadioButton.setBackground(Color.CYAN);
        optionBRadioButton.setFont(optionRadioFont);
        optionBRadioButton.setBackground(Color.CYAN);
        optionCRadioButton.setFont(optionRadioFont);
        optionCRadioButton.setBackground(Color.CYAN);
        optionDRadioButton.setFont(optionRadioFont);
        optionDRadioButton.setBackground(Color.CYAN);

        nextButton = new JButton("Next");
        Font nextbtnFont = new Font("Arial", Font.BOLD,25);
        nextButton.setFont(nextbtnFont);
        nextButton.setBounds(100,100,100,100);
        nextButton.setBackground(Color.darkGray);
        nextButton.setForeground(Color.white);

        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkAnswer();
                loadNextQuestion();
            }
        });

        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new GridLayout(4, 1));
        optionsPanel.setBackground(Color.CYAN); // ADD COLOR:
        optionsPanel.add(optionARadioButton);
        optionsPanel.add(optionBRadioButton);
        optionsPanel.add(optionCRadioButton);
        optionsPanel.add(optionDRadioButton);

        panel.add(questionTextArea, BorderLayout.NORTH);
        panel.add(optionsPanel, BorderLayout.CENTER);
        panel.add(nextButton, BorderLayout.SOUTH);
    }

    private void loadNextQuestion() {
        try {
//            String Questionquery = "SELECT * FROM questions LIMIT 1 OFFSET";
//            PreparedStatement QuestionRetrive = connection.prepareStatement(Questionquery);
//            resultSet = QuestionRetrive.executeQuery();
            resultSet = statement.executeQuery("SELECT * FROM questions LIMIT 1 OFFSET " + currentQuestion);
            if (resultSet.next()) {
                String questionText = resultSet.getString("question_text");
                String optionA = resultSet.getString("option_a");
                String optionB = resultSet.getString("option_b");
                String optionC = resultSet.getString("option_c");
                String optionD = resultSet.getString("option_d");

                questionTextArea.setText("Q: " + questionText);
                optionARadioButton.setText("A. " + optionA);
                optionBRadioButton.setText("B. " + optionB);
                optionCRadioButton.setText("C. " + optionC);
                optionDRadioButton.setText("D. " + optionD);

                clearSelection();
                currentQuestion++;
            } else {
                // No more questions, display the score
                JOptionPane.showMessageDialog(this, "Quiz completed!\nYour Score: " + score);
                // insert my code:
                if(scoreUpdateAndInsert()) {
                    System.out.println("Return True: ");

                    // DataBase Connect To Update Score Value by user New Score:
                    String jdbcUrl = "jdbc:mysql://localhost:3306/quizdb";
                    String dbUser = "root";
                    String dbPassword = "HelloWorld+1";

                    try(Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)) {
                        String query = "UPDATE score SET user_score = ? WHERE username = ?";
                        PreparedStatement preparedStatement = connection.prepareStatement(query);
                        preparedStatement.setInt(1, score);
                        preparedStatement.setString(2,endScoreUserName);
                        int rowAffected = preparedStatement.executeUpdate();

                        if(rowAffected > 0) {
                            System.out.println("Score Update Successfully");
                        } else {
                            System.out.println("Data Not Update: ");
                        }

                    } catch (SQLException e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this, "Error retrieving score from the database.");
                    }

                } else {
                    System.out.println("Return False: Create New Enter TO score Table: ");

                    String jdbcUrl = "jdbc:mysql://localhost:3306/quizdb";
                    String dbUser = "root";
                    String dbPassword = "HelloWorld+1";
                    String databasepresentUser;

                    try (Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)) {
                        String query = "INSERT INTO score(username,user_score) VALUES (?, ?)";
                        PreparedStatement preparedStatement = connection.prepareStatement(query);
                        preparedStatement.setString(1, endScoreUserName);
                        preparedStatement.setInt(2, score);
                        int rowAffected = preparedStatement.executeUpdate();

                        if(rowAffected > 0) {
                            System.out.println("User Data Inserted Successfully!");
                        } else {
                            System.out.println("User Data Not Inserted! ");
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this, "Error retrieving score from the database.");
                    }

                }
                // end my code:
                // new EndGameGUI(endScoreUserName);
                // new EndGameGUI(endScoreUserName); // Call End WIndow;
                // Call End Window:
                new EndWindow(score,endScoreUserName).setVisible(true);
                dispose();
//                System.exit(0);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void checkAnswer() {
        try {
            resultSet = statement.executeQuery("SELECT correct_option FROM questions LIMIT 1 OFFSET " + (currentQuestion - 1));
            if (resultSet.next()) {
                String correctOption = resultSet.getString("correct_option");
                if (optionARadioButton.isSelected() && correctOption.equals("A")) {
                    score++;
                } else if (optionBRadioButton.isSelected() && correctOption.equals("B")) {
                    score++;
                } else if (optionCRadioButton.isSelected() && correctOption.equals("C")) {
                    score++;
                } else if (optionDRadioButton.isSelected() && correctOption.equals("D")) {
                    score++;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearSelection() {
        optionGroup.clearSelection();
    }

    // My Function to Connect Database Update the Score of current User:
    private Boolean scoreUpdateAndInsert() {
        String jdbcUrl = "jdbc:mysql://localhost:3306/quizdb";
        String dbUser = "root";
        String dbPassword = "HelloWorld+1";
        String databasepresentUser;

        try (Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)) {
            String query = "SELECT username FROM score WHERE username = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, endScoreUserName);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                databasepresentUser = resultSet.getString("username");
                System.out.println("User Found! ");
                System.out.println(databasepresentUser);
                return true;
            } else {
                System.out.println("User Not Found! ");
                return  false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error retrieving score from the database.");
        }
        return false;

    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new QuizWindow(" "));

    }
}
