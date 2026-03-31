
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.Date;

class Connectivity {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static final String URL = "jdbc:mysql://localhost:3306/project";
    private static final String USER = "root";
    private static final String PASSWORD = "saiki$18";

    public static Connection connectingToDatabase() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}

class Login {
    String r;
    int id;

    String ToLogin(String x, String y) {
        try {
            Connection conn = Connectivity.connectingToDatabase();
            String query = "SELECT role, id FROM users WHERE name = ? AND password = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, x);
                pstmt.setString(2, y);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        r = rs.getString("role");
                        id = rs.getInt("id");
                    } else {
                        System.out.println("NO record found");
                    }
                }
            } catch (SQLException e) {
                System.out.println("error : " + e.getMessage());
            }
            conn.close();
        } catch (SQLException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
        return r;
    }

    Login() {
        JFrame f = new JFrame("Login Portal");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("Login Portal", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        usernamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        usernamePanel.add(usernameLabel);
        usernamePanel.add(usernameField);
        mainPanel.add(usernamePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passwordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        passwordPanel.add(passwordLabel);
        passwordPanel.add(passwordField);
        mainPanel.add(passwordPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        loginButton.setBackground(Color.BLUE);
        loginButton.setForeground(Color.WHITE);
        JButton createAccountButton = new JButton("Create Account");
        createAccountButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        createAccountButton.setBackground(Color.GREEN);
        createAccountButton.setForeground(Color.WHITE);
        buttonPanel.add(loginButton);
        buttonPanel.add(createAccountButton);
        mainPanel.add(buttonPanel);

        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String user = usernameField.getText();
                String password = new String(passwordField.getPassword());
                String role = ToLogin(user, password);
                if (role != null && role.equalsIgnoreCase("T")) {
                    new Teacher(user, password, id);
                    f.dispose();
                } else if (role != null && role.equalsIgnoreCase("S")) {
                    new Student(id);
                    f.dispose();
                } else {
                    JOptionPane.showMessageDialog(f, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        createAccountButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new CreateAccount();
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class CreateAccount {
    public static void CreateAcc(String user, String email, String password, String role, JFrame f) {
        try (Connection conn = Connectivity.connectingToDatabase()) {
            String query = "Insert into users (name,email,password,role) values( ?,?,?,?)";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, user);
                pstmt.setString(2, email);
                pstmt.setString(3, password);
                pstmt.setString(4, role);
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected == 1) {
                    JOptionPane.showMessageDialog(f, "Account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    f.dispose();
                    new CreateAccount();
                }
            } catch (SQLException ex) {
                System.out.println("error : " + ex.getMessage());
            }
        } catch (SQLException ex) {
            System.out.println("Connection error: " + ex.getMessage());
        }
    }

    CreateAccount() {
        JFrame f = new JFrame("Create Account");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("Create new Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel nameLabel = new JLabel("Username:");
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JTextField nameField = new JTextField(20);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        namePanel.add(nameLabel);
        namePanel.add(nameField);
        mainPanel.add(namePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel emailPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        emailPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JTextField emailField = new JTextField(20);
        emailField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        emailPanel.add(emailLabel);
        emailPanel.add(emailField);
        mainPanel.add(emailPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel pwdPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pwdPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel pwdLabel = new JLabel("Password:");
        pwdLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JPasswordField pwdField = new JPasswordField(20);
        pwdField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        pwdPanel.add(pwdLabel);
        pwdPanel.add(pwdField);
        mainPanel.add(pwdPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rolePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel roleLabel = new JLabel("Choose your role:");
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JRadioButton Teacher = new JRadioButton("Teacher");
        Teacher.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JRadioButton Student = new JRadioButton("Student");
        Student.setFont(new Font("SansSerif", Font.PLAIN, 20));
        ButtonGroup radioGroup = new ButtonGroup();
        radioGroup.add(Teacher);
        radioGroup.add(Student);
        rolePanel.add(roleLabel);
        rolePanel.add(Teacher);
        rolePanel.add(Student);
        mainPanel.add(rolePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton createButton = new JButton("Create");
        createButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        createButton.setBackground(Color.BLUE);
        createButton.setForeground(Color.WHITE);
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        buttonPanel.add(createButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel);

        createButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String user = null;
                String email = null;
                String password = null;
                String role = "";
                int permit = 0;
                user = nameField.getText();
                if (user.equals("")) {
                    JOptionPane.showMessageDialog(f, "Please enter username", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    password = new String(pwdField.getPassword());
                    if (password.equals("")) {
                        JOptionPane.showMessageDialog(f, "Please enter password", "Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        email = new String(emailField.getText());
                        if (email.equals("")) {
                            JOptionPane.showMessageDialog(f, "Please enter email", "Error", JOptionPane.ERROR_MESSAGE);
                        } else {
                            if (Teacher.isSelected()) {
                                role = "T";
                                permit++;
                            } else if (Student.isSelected()) {
                                role = "S";
                                permit++;
                            } else {
                                role = "None selected";
                                JOptionPane.showMessageDialog(f, "Please select role", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                            if (permit > 0)
                                CreateAccount.CreateAcc(user, email, password, role, f);
                        }
                    }
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new Login();
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class Teacher {
    String name;
    String pass;
    int id;

    Teacher(String x, String y, int t_id) {
        name = x;
        pass = y;
        id = t_id;

        JFrame f = new JFrame("Teacher Dashboard");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel welcomeLabel = new JLabel("Welcome, " + name + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(welcomeLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton createCourseButton = new JButton("Create Course");
        createCourseButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        createCourseButton.setBackground(Color.GREEN);
        createCourseButton.setForeground(Color.WHITE);
        JButton viewCoursesButton = new JButton("View Courses");
        viewCoursesButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        viewCoursesButton.setBackground(Color.CYAN);
        viewCoursesButton.setForeground(Color.BLACK);
        buttonPanel.add(createCourseButton);
        buttonPanel.add(viewCoursesButton);
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        logoutButton.setBackground(Color.ORANGE);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(logoutButton);

        createCourseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new CreateCourseWindow(name, pass, id, f);
            }
        });

        viewCoursesButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new TeacherViewCoursesWindow(name, pass, id, f);
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new Login();
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class CreateCourseWindow {
    CreateCourseWindow(String name, String pass, int id, JFrame parent) {
        JFrame f = new JFrame("Create Course");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("Create Course", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel courseNamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        courseNamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel courseNameLabel = new JLabel("Course Name:");
        courseNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JTextField courseNameField = new JTextField(20);
        courseNameField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        courseNamePanel.add(courseNameLabel);
        courseNamePanel.add(courseNameField);
        mainPanel.add(courseNamePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton createButton = new JButton("Create");
        createButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        createButton.setBackground(Color.GREEN);
        createButton.setForeground(Color.WHITE);
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        buttonPanel.add(createButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel);

        createButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String courseName = courseNameField.getText();
                if (courseName != null && !courseName.trim().isEmpty()) {
                    try {
                        Connection conn = Connectivity.connectingToDatabase();
                        String query = "INSERT INTO course (course_name, id) VALUES (?, ?)";
                        PreparedStatement stmt = conn.prepareStatement(query);
                        stmt.setString(1, courseName.trim());
                        stmt.setInt(2, id);
                        int rowsAffected = stmt.executeUpdate();
                        if (rowsAffected > 0) {
                            JOptionPane.showMessageDialog(f, "Course created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            new Teacher(name, pass, id);
                            f.dispose();
                            parent.dispose();
                        } else {
                            JOptionPane.showMessageDialog(f, "Failed to create course.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                        conn.close();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(f, "Error creating course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(f, "Please enter a course name.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class TeacherViewCoursesWindow {
    public static boolean deleteCourse(int courseId, int userId, JFrame frame) {
        try (Connection conn = Connectivity.connectingToDatabase()) {
            conn.setAutoCommit(false);
            try {
                String verifyQuery = "SELECT id FROM course WHERE course_id = ? AND id = ?";
                try (PreparedStatement verifyStmt = conn.prepareStatement(verifyQuery)) {
                    verifyStmt.setInt(1, courseId);
                    verifyStmt.setInt(2, userId);
                    try (ResultSet rs = verifyStmt.executeQuery()) {
                        if (!rs.next()) {
                            JOptionPane.showMessageDialog(frame, "You can only delete courses you created.", "Error", JOptionPane.ERROR_MESSAGE);
                            conn.rollback();
                            return false;
                        }
                    }
                }

                String deleteSubmissionsQuery = "DELETE FROM studentsubmissions WHERE assignment_id IN (SELECT assignment_id FROM UploadedAssignments WHERE course_id = ?)";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSubmissionsQuery)) {
                    deleteStmt.setInt(1, courseId);
                    deleteStmt.executeUpdate();
                }

                String deleteAssignmentsQuery = "DELETE FROM UploadedAssignments WHERE course_id = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteAssignmentsQuery)) {
                    deleteStmt.setInt(1, courseId);
                    deleteStmt.executeUpdate();
                }

                String deleteEnrollmentsQuery = "DELETE FROM student_course WHERE CourseID = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteEnrollmentsQuery)) {
                    deleteStmt.setInt(1, courseId);
                    deleteStmt.executeUpdate();
                }

                String deleteCourseQuery = "DELETE FROM course WHERE course_id = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteCourseQuery)) {
                    deleteStmt.setInt(1, courseId);
                    int rowsAffected = deleteStmt.executeUpdate();
                    if (rowsAffected > 0) {
                        conn.commit();
                        JOptionPane.showMessageDialog(frame, "Course deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        return true;
                    } else {
                        conn.rollback();
                        JOptionPane.showMessageDialog(frame, "Course not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(frame, "Error deleting course: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    TeacherViewCoursesWindow(String name, String pass, int id, JFrame parent) {
        JFrame f = new JFrame("View Courses");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("View Courses", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JComboBox<String> courseDropdown = new JComboBox<>();
        courseDropdown.setFont(new Font("SansSerif", Font.PLAIN, 20));
        courseDropdown.setMaximumSize(new Dimension(400, 40));
        courseDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);
        List<Integer> courseIds = new ArrayList<>();
        try {
            Connection conn = Connectivity.connectingToDatabase();
            String query = "SELECT c.course_name, c.course_id FROM course c WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            List<String> courses = new ArrayList<>();
            while (rs.next()) {
                courses.add(rs.getString("course_name"));
                courseIds.add(rs.getInt("course_id"));
            }
            conn.close();

            if (courses.isEmpty()) {
                JOptionPane.showMessageDialog(f, "No courses found.", "Info", JOptionPane.INFORMATION_MESSAGE);
                f.dispose();
                return;
            }

            for (String course : courses) {
                courseDropdown.addItem(course);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(f, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            f.dispose();
            return;
        }

        mainPanel.add(courseDropdown);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton openButton = new JButton("Open");
        openButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        openButton.setBackground(Color.CYAN);
        openButton.setForeground(Color.BLACK);
        JButton deleteButton = new JButton("Delete");
        deleteButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        buttonPanel.add(openButton);
        buttonPanel.add(deleteButton);
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(backButton);

        openButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) courseDropdown.getSelectedItem();
                if (selectedCourse != null) {
                    int index = courseDropdown.getSelectedIndex();
                    int c_id = courseIds.get(index);
                    new ShowAssignmentsForTeacher(c_id, selectedCourse, name, pass);
                    f.dispose();
                    parent.dispose();
                }
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) courseDropdown.getSelectedItem();
                if (selectedCourse != null) {
                    int index = courseDropdown.getSelectedIndex();
                    int c_id = courseIds.get(index);
                    int confirm = JOptionPane.showConfirmDialog(f, "Are you sure you want to delete this course? This will remove all related assignments and submissions.", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (TeacherViewCoursesWindow.deleteCourse(c_id, id, f)) {
                            new Teacher(name, pass, id);
                            f.dispose();
                            parent.dispose();
                        }
                    }
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class ShowAssignmentsForTeacher {
    int assignment_id;
    boolean check;

    public static Map<String, Integer> getAssignmentStats(int courseId, int assignmentId, JFrame frame) {
        Map<String, Integer> stats = new HashMap<>();
        try (Connection conn = Connectivity.connectingToDatabase()) {
            String submissionQuery = "SELECT submission_count FROM uploadedassignments WHERE assignment_id = ?";
            try (PreparedStatement submissionStmt = conn.prepareStatement(submissionQuery)) {
                submissionStmt.setInt(1, assignmentId);
                try (ResultSet rs = submissionStmt.executeQuery()) {
                    if (rs.next()) {
                        stats.put("submission_count", rs.getInt("submission_count"));
                    } else {
                        stats.put("submission_count", 0);
                    }
                }
            }

            String studentQuery = "SELECT COUNT(*) AS total_students FROM student_course WHERE CourseID = ?";
            try (PreparedStatement studentStmt = conn.prepareStatement(studentQuery)) {
                studentStmt.setInt(1, courseId);
                try (ResultSet rs = studentStmt.executeQuery()) {
                    if (rs.next()) {
                        stats.put("total_students", rs.getInt("total_students"));
                    } else {
                        stats.put("total_students", 0);
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error fetching stats: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return stats;
    }

    public static boolean deleteAssignment(int assignmentId, JFrame frame) {
        try (Connection conn = Connectivity.connectingToDatabase()) {
            conn.setAutoCommit(false);
            try {
                String deleteSubmissionsQuery = "DELETE FROM studentsubmissions WHERE assignment_id = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSubmissionsQuery)) {
                    deleteStmt.setInt(1, assignmentId);
                    deleteStmt.executeUpdate();
                }

                String deleteAssignmentQuery = "DELETE FROM uploadedassignments WHERE assignment_id = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteAssignmentQuery)) {
                    deleteStmt.setInt(1, assignmentId);
                    int rowsAffected = deleteStmt.executeUpdate();
                    if (rowsAffected > 0) {
                        conn.commit();
                        return true;
                    } else {
                        conn.rollback();
                        JOptionPane.showMessageDialog(frame, "Assignment not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(frame, "Error deleting assignment: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    ShowAssignmentsForTeacher(int c_id, String c_name, String n, String pass) {
        JFrame f = new JFrame(c_name + " Assignments");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel(c_name + " Assignments", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton createButton = new JButton("Create Assignment");
        createButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        createButton.setBackground(Color.GREEN);
        createButton.setForeground(Color.WHITE);
        createButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(createButton);
        mainPanel.add(Box.createVerticalStrut(20));

        JComboBox<String> assignmentDropdown = new JComboBox<>();
        assignmentDropdown.setFont(new Font("SansSerif", Font.PLAIN, 20));
        assignmentDropdown.setMaximumSize(new Dimension(400, 40));
        assignmentDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);
        List<Integer> assignmentIds = new ArrayList<>();
        JTextArea statsArea = new JTextArea(5, 30);
        statsArea.setFont(new Font("SansSerif", Font.PLAIN, 20));
        statsArea.setEditable(false);

        try {
            Connection conn = Connectivity.connectingToDatabase();
            String query = "SELECT ua.title, ua.assignment_id, ua.upload_date, ua.deadline, ua.filename, ua.file_data FROM UploadedAssignments ua JOIN course c ON ua.course_id = c.course_id WHERE c.course_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, c_id);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String title = rs.getString("title");
                String uploadDate = rs.getString("upload_date");
                String deadline = rs.getString("deadline");
                assignment_id = rs.getInt("assignment_id");
                assignmentDropdown.addItem("Title: " + title + ", Uploaded: " + uploadDate + ", Deadline: " + deadline);
                assignmentIds.add(assignment_id);
                check = true;
            }
            conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(f, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            f.dispose();
            return;
        }

        if (check) {
            mainPanel.add(assignmentDropdown);
            mainPanel.add(Box.createVerticalStrut(20));
        }

        mainPanel.add(new JScrollPane(statsArea));
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton deleteButton = new JButton("Delete");
        deleteButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel);

        assignmentDropdown.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int index = assignmentDropdown.getSelectedIndex();
                if (index >= 0) {
                    assignment_id = assignmentIds.get(index);
                    try {
                        Connection conn = Connectivity.connectingToDatabase();
                        Map<String, Integer> stats = ShowAssignmentsForTeacher.getAssignmentStats(c_id, assignment_id, f);
                        int submissionCount = stats.getOrDefault("submission_count", 0);
                        int totalStudents = stats.getOrDefault("total_students", 0);

                        StringBuilder studentsSubmitted = new StringBuilder();
                        String query2 = "SELECT name FROM users WHERE id = ANY (SELECT id FROM studentsubmissions WHERE assignment_id = ?)";
                        try (PreparedStatement pstmt3 = conn.prepareStatement(query2)) {
                            pstmt3.setInt(1, assignment_id);
                            try (ResultSet rs3 = pstmt3.executeQuery()) {
                                while (rs3.next()) {
                                    studentsSubmitted.append(rs3.getString("name")).append(", ");
                                }
                            }
                        }
                        String students = studentsSubmitted.length() > 0 ? studentsSubmitted.substring(0, studentsSubmitted.length() - 2) : "None";
                        statsArea.setText("Submissions: " + submissionCount + " / " + totalStudents + " students\nStudents who have submitted: " + students);
                        conn.close();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(f, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        createButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new UploadAssignment(n, pass, c_name);
                f.dispose();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int index = assignmentDropdown.getSelectedIndex();
                if (index >= 0) {
                    assignment_id = assignmentIds.get(index);
                    int confirm = JOptionPane.showConfirmDialog(f, "Are you sure you want to delete this assignment?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (ShowAssignmentsForTeacher.deleteAssignment(assignment_id, f)) {
                            JOptionPane.showMessageDialog(f, "Assignment deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            new ShowAssignmentsForTeacher(c_id, c_name, n, pass);
                            f.dispose();
                        }
                    }
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    Connection conn = Connectivity.connectingToDatabase();
                    String query = "SELECT id FROM users WHERE name = ? AND password = ?";
                    PreparedStatement pstmt = conn.prepareStatement(query);
                    pstmt.setString(1, n);
                    pstmt.setString(2, pass);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        new Teacher(n, pass, rs.getInt("id"));
                    }
                    conn.close();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(f, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class UploadAssignment {
    int user_id;
    LocalDate today = LocalDate.now();

    UploadAssignment(String x, String y, String course) {
        try {
            Connection conn = Connectivity.connectingToDatabase();
            String query = "SELECT id FROM users WHERE name = ? AND password = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, x);
                pstmt.setString(2, y);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    user_id = rs.getInt("id");
                }
            } catch (SQLException e) {
                System.out.println("error : " + e.getMessage());
            }
            conn.close();
        } catch (SQLException e) {
            System.out.println("Something went error: " + e.getMessage());
        }

        JFrame f = new JFrame("Upload Assignment");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("Upload Assignment", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel titleFieldLabel = new JLabel("Title:");
        titleFieldLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JTextField titleField = new JTextField(20);
        titleField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        titlePanel.add(titleFieldLabel);
        titlePanel.add(titleField);
        mainPanel.add(titlePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel deadlinePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        deadlinePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel deadlineLabel = new JLabel("Deadline (YYYY-MM-DD):");
        deadlineLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JTextField deadlineField = new JTextField(20);
        deadlineField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        deadlinePanel.add(deadlineLabel);
        deadlinePanel.add(deadlineField);
        mainPanel.add(deadlinePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton uploadButton = new JButton("Upload File");
        uploadButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        uploadButton.setBackground(Color.GREEN);
        uploadButton.setForeground(Color.WHITE);
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        buttonPanel.add(uploadButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel);

        uploadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String assign_name = titleField.getText();
                String dl = deadlineField.getText();
                LocalDate enteredDate = LocalDate.parse(dl);
                if (enteredDate.isBefore(today)) {
                    JOptionPane.showMessageDialog(null, "Deadline cannot be in the past!", "Invalid Date", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String selectedCourse = course;
                if (assign_name.isEmpty() || dl.isEmpty() || selectedCourse == null) {
                    JOptionPane.showMessageDialog(f, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int cid = 0;
                try {
                    Connection conn = Connectivity.connectingToDatabase();
                    String courseQuery = "SELECT course_id FROM course WHERE course_name = ?";
                    PreparedStatement ps = conn.prepareStatement(courseQuery);
                    ps.setString(1, selectedCourse);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        cid = rs.getInt("course_id");
                    } else {
                        JOptionPane.showMessageDialog(f, "Course not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    LocalDate currentDate = LocalDate.now();
                    java.sql.Date currentSqlDate = java.sql.Date.valueOf(currentDate);
                    JFileChooser fc = new JFileChooser();
                    int selection = fc.showOpenDialog(f);
                    if (selection == JFileChooser.APPROVE_OPTION) {
                        File selectedFile = fc.getSelectedFile();
                        String fileName = selectedFile.getName();
                        try (FileInputStream fis = new FileInputStream(selectedFile)) {
                            Connection conn2 = Connectivity.connectingToDatabase();
                            String query = "INSERT INTO UploadedAssignments (id, title, filename, upload_date, deadline, file_data, course_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
                            PreparedStatement pstmt = conn2.prepareStatement(query);
                            pstmt.setInt(1, user_id);
                            pstmt.setString(2, assign_name);
                            pstmt.setString(3, fileName);
                            pstmt.setDate(4, currentSqlDate);
                            pstmt.setString(5, dl);
                            pstmt.setBinaryStream(6, fis, (int) selectedFile.length());
                            pstmt.setInt(7, cid);
                            pstmt.executeUpdate();
                            JOptionPane.showMessageDialog(f, "File uploaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            conn2.close();
                            new Teacher(x, y, user_id);
                            f.dispose();
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(f, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                    conn.close();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(f, "File error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new Teacher(x, y, user_id);
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class Student {
    Student(int std_id) {
        JFrame f = new JFrame("Student Dashboard");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        String studentName = "Student";
        try {
            Connection conn = Connectivity.connectingToDatabase();
            String query = "SELECT name FROM users WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, std_id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String fetchedName = rs.getString("name");
                if (fetchedName != null && !fetchedName.trim().isEmpty()) {
                    studentName = fetchedName;
                }
            }
            conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(f, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel welcomeLabel = new JLabel("Welcome, " + studentName + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(welcomeLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton searchCoursesButton = new JButton("Search Courses");
        searchCoursesButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        searchCoursesButton.setBackground(Color.CYAN);
        searchCoursesButton.setForeground(Color.BLACK);
        JButton viewCoursesButton = new JButton("View Enrolled Courses");
        viewCoursesButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        viewCoursesButton.setBackground(Color.CYAN);
        viewCoursesButton.setForeground(Color.BLACK);
        buttonPanel.add(searchCoursesButton);
        buttonPanel.add(viewCoursesButton);
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        logoutButton.setBackground(Color.ORANGE);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(logoutButton);

        searchCoursesButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new StudentSearchCoursesWindow(std_id, f);
            }
        });

        viewCoursesButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new StudentViewCoursesWindow(std_id, f);
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new Login();
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class StudentSearchCoursesWindow {
    public static List<Map<String, Object>> searchCourses(String query, int studentId, JFrame frame) {
        List<Map<String, Object>> courses = new ArrayList<>();
        try (Connection conn = Connectivity.connectingToDatabase()) {
            String sql = "SELECT course_id, course_name FROM course WHERE course_name LIKE ? AND course_id NOT IN (SELECT CourseID FROM student_course WHERE StudentID = ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, "%" + query + "%");
                stmt.setInt(2, studentId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> course = new HashMap<>();
                        course.put("course_id", rs.getInt("course_id"));
                        course.put("course_name", rs.getString("course_name"));
                        courses.add(course);
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error searching courses: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return courses;
    }

    public static boolean requestEnrollment(int studentId, int courseId, JFrame frame) {
        try (Connection conn = Connectivity.connectingToDatabase()) {
            String checkQuery = "SELECT COUNT(*) FROM student_course WHERE StudentID = ? AND CourseID = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, studentId);
                checkStmt.setInt(2, courseId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(frame, "You are already enrolled in this course.", "Info", JOptionPane.INFORMATION_MESSAGE);
                        return false;
                    }
                }
            }

            String enrollQuery = "INSERT INTO student_course (StudentID, CourseID) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(enrollQuery)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, courseId);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(frame, "Successfully enrolled in the course!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    return true;
                } else {
                    JOptionPane.showMessageDialog(frame, "Failed to enroll in the course.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error enrolling in course: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    StudentSearchCoursesWindow(int std_id, JFrame parent) {
        JFrame f = new JFrame("Search Courses");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("Search Courses", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel searchLabel = new JLabel("Course Name:");
        searchLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        mainPanel.add(searchPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton searchButton = new JButton("Search");
        searchButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        searchButton.setBackground(Color.CYAN);
        searchButton.setForeground(Color.BLACK);
        JButton enrollButton = new JButton("Enroll");
        enrollButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        enrollButton.setBackground(Color.GREEN);
        enrollButton.setForeground(Color.WHITE);
        buttonPanel.add(searchButton);
        buttonPanel.add(enrollButton);
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JComboBox<String> courseDropdown = new JComboBox<>();
        courseDropdown.setFont(new Font("SansSerif", Font.PLAIN, 20));
        courseDropdown.setMaximumSize(new Dimension(400, 40));
        courseDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);
        List<Integer> courseIds = new ArrayList<>();
        mainPanel.add(courseDropdown);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(backButton);

        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String query = searchField.getText();
                if (query != null && !query.trim().isEmpty()) {
                    List<Map<String, Object>> courses = StudentSearchCoursesWindow.searchCourses(query, std_id, f);
                    courseDropdown.removeAllItems();
                    courseIds.clear();
                    if (courses.isEmpty()) {
                        JOptionPane.showMessageDialog(f, "No courses found.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        for (Map<String, Object> course : courses) {
                            courseDropdown.addItem((String) course.get("course_name"));
                            courseIds.add((Integer) course.get("course_id"));
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(f, "Please enter a search query.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        enrollButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) courseDropdown.getSelectedItem();
                if (selectedCourse != null) {
                    int index = courseDropdown.getSelectedIndex();
                    int courseId = courseIds.get(index);
                    if (StudentSearchCoursesWindow.requestEnrollment(std_id, courseId, f)) {
                        new Student(std_id);
                        f.dispose();
                        parent.dispose();
                    }
                } else {
                    JOptionPane.showMessageDialog(f, "Please select a course.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class StudentViewCoursesWindow {
    public static boolean leaveCourse(int studentId, int courseId, JFrame frame) {
        try (Connection conn = Connectivity.connectingToDatabase()) {
            String query = "DELETE FROM student_course WHERE StudentID = ? AND CourseID = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, courseId);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(frame, "Successfully left the course.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    return true;
                } else {
                    JOptionPane.showMessageDialog(frame, "You are not enrolled in this course.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error leaving course: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    StudentViewCoursesWindow(int std_id, JFrame parent) {
        JFrame f = new JFrame("View Enrolled Courses");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("View Enrolled Courses", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JComboBox<String> courseDropdown = new JComboBox<>();
        courseDropdown.setFont(new Font("SansSerif", Font.PLAIN, 20));
        courseDropdown.setMaximumSize(new Dimension(400, 40));
        courseDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);
        List<Integer> courseIds = new ArrayList<>();
        List<String> teachers = new ArrayList<>();
        try {
            Connection conn = Connectivity.connectingToDatabase();
            String query = "SELECT u.name, c.course_name, c.course_id, c.id AS creator_id " +
                          "FROM student_course sc " +
                          "JOIN course c ON sc.CourseID = c.course_id " +
                          "JOIN users u ON c.id = u.id " +
                          "WHERE sc.StudentID = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, std_id);
            ResultSet rs = stmt.executeQuery();

            List<String> courses = new ArrayList<>();
            boolean hasCourses = false;
            while (rs.next()) {
                hasCourses = true;
                courses.add(rs.getString("course_name"));
                courseIds.add(rs.getInt("course_id"));
                teachers.add(rs.getString("name"));
            }
            conn.close();

            if (!hasCourses) {
                JOptionPane.showMessageDialog(f, "No courses enrolled yet.", "Info", JOptionPane.INFORMATION_MESSAGE);
                f.dispose();
                return;
            }

            for (String course : courses) {
                courseDropdown.addItem(course);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(f, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            f.dispose();
            return;
        }

        mainPanel.add(courseDropdown);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel teacherLabel = new JLabel("Teacher: ");
        teacherLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        teacherLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(teacherLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        courseDropdown.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int index = courseDropdown.getSelectedIndex();
                if (index >= 0) {
                    teacherLabel.setText("Teacher: " + teachers.get(index));
                }
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton openButton = new JButton("Open");
        openButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        openButton.setBackground(Color.CYAN);
        openButton.setForeground(Color.BLACK);
        JButton leaveButton = new JButton("Leave");
        leaveButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        leaveButton.setBackground(Color.RED);
        leaveButton.setForeground(Color.WHITE);
        buttonPanel.add(openButton);
        buttonPanel.add(leaveButton);
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(backButton);

        openButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) courseDropdown.getSelectedItem();
                if (selectedCourse != null) {
                    int index = courseDropdown.getSelectedIndex();
                    int c_id = courseIds.get(index);
                    new ShowAssignmentsForStudent(c_id, selectedCourse, std_id);
                    f.dispose();
                    parent.dispose();
                }
            }
        });

        leaveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) courseDropdown.getSelectedItem();
                if (selectedCourse != null) {
                    int index = courseDropdown.getSelectedIndex();
                    int c_id = courseIds.get(index);
                    int confirm = JOptionPane.showConfirmDialog(f, "Are you sure you want to leave this course?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (StudentViewCoursesWindow.leaveCourse(std_id, c_id, f)) {
                            new Student(std_id);
                            f.dispose();
                            parent.dispose();
                        }
                    }
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class ShowAssignmentsForStudent {
    int present_ass_id;
    LocalDate deadline;
    LocalDate today = LocalDate.now();

    ShowAssignmentsForStudent(int c_id, String c_name, int std) {
        JFrame f = new JFrame(c_name + " Assignments");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel(c_name + " Assignments", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JComboBox<String> assignmentDropdown = new JComboBox<>();
        assignmentDropdown.setFont(new Font("SansSerif", Font.PLAIN, 20));
        assignmentDropdown.setMaximumSize(new Dimension(400, 40));
        assignmentDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);
        List<Integer> assignmentIds = new ArrayList<>();
        List<String> filenames = new ArrayList<>();
        List<Blob> fileData = new ArrayList<>();
        boolean hasSubmitted = false;

        try {
            Connection conn = Connectivity.connectingToDatabase();
            String query = "SELECT ua.title, ua.upload_date, ua.deadline, ua.filename, ua.assignment_id, ua.file_data FROM UploadedAssignments ua JOIN course c ON ua.course_id = c.course_id WHERE c.course_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, c_id);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String title = rs.getString("title");
                String uploadDate = rs.getString("upload_date");
                java.sql.Date sqlDate = rs.getDate("deadline");
                if (sqlDate != null) {
                    deadline = sqlDate.toLocalDate();
                }
                present_ass_id = rs.getInt("assignment_id");
                assignmentDropdown.addItem("Title: " + title + ", Uploaded: " + uploadDate + ", Deadline: " + deadline);
                assignmentIds.add(present_ass_id);
                filenames.add(rs.getString("filename"));
                fileData.add(rs.getBlob("file_data"));

                String checkQuery = "SELECT COUNT(*) FROM studentsubmissions WHERE id = ? AND assignment_id = ?";
                try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                    checkStmt.setInt(1, std);
                    checkStmt.setInt(2, present_ass_id);
                    try (ResultSet checkRs = checkStmt.executeQuery()) {
                        if (checkRs.next() && checkRs.getInt(1) > 0) {
                            hasSubmitted = true;
                        }
                    }
                }
            }
            conn.close();

            if (assignmentDropdown.getItemCount() == 0) {
                JOptionPane.showMessageDialog(f, "No assignments found for this course.", "Info", JOptionPane.INFORMATION_MESSAGE);
                new Student(std);
                f.dispose();
                return;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(f, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            new Student(std);
            f.dispose();
            return;
        }

        JLabel statusLabel = new JLabel("Status: " + (hasSubmitted ? "Submitted" : "Not Submitted"));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(statusLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        mainPanel.add(assignmentDropdown);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton submitButton = new JButton("Submit");
        submitButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        submitButton.setBackground(Color.GREEN);
        submitButton.setForeground(Color.WHITE);
        submitButton.setEnabled(!hasSubmitted);
        JButton downloadButton = new JButton("Download");
        downloadButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        downloadButton.setBackground(Color.CYAN);
        downloadButton.setForeground(Color.BLACK);
        buttonPanel.add(submitButton);
        buttonPanel.add(downloadButton);
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(backButton);

        assignmentDropdown.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int index = assignmentDropdown.getSelectedIndex();
                if (index >= 0) {
                    present_ass_id = assignmentIds.get(index);

                    try {
                        Connection conn = Connectivity.connectingToDatabase();
                        String query = "SELECT deadline FROM UploadedAssignments WHERE assignment_id = ?";
                        PreparedStatement stmt = conn.prepareStatement(query);
                        stmt.setInt(1, present_ass_id);
                        ResultSet rs = stmt.executeQuery();
                        if (rs.next()) {
                            java.sql.Date sqlDate = rs.getDate("deadline");
                            if (sqlDate != null) {
                                deadline = sqlDate.toLocalDate();
                            }
                        }
                        conn.close();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }

                    boolean newSubmissionStatus = false;
                    try {
                        Connection conn = Connectivity.connectingToDatabase();
                        String checkQuery = "SELECT COUNT(*) FROM studentsubmissions WHERE id = ? AND assignment_id = ?";
                        PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
                        checkStmt.setInt(1, std);
                        checkStmt.setInt(2, present_ass_id);
                        ResultSet checkRs = checkStmt.executeQuery();
                        if (checkRs.next() && checkRs.getInt(1) > 0) {
                            newSubmissionStatus = true;
                        }
                        conn.close();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }

                    statusLabel.setText("Status: " + (newSubmissionStatus ? "Submitted" : "Not Submitted"));
                    submitButton.setEnabled(!newSubmissionStatus && !today.isAfter(deadline));

                    if (today.isAfter(deadline)) {
                        submitButton.setEnabled(false);
                        statusLabel.setText("Status: Deadline passed! You cannot submit the assignment.");
                        statusLabel.setForeground(Color.RED);
                    } else {
                        statusLabel.setForeground(Color.BLACK);
                    }
                }
            }
        });

        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int index = assignmentDropdown.getSelectedIndex();
                present_ass_id = assignmentIds.get(index);
                new SubmitAssignment(std, present_ass_id, c_id, c_name);
                f.dispose();
            }
        });

        downloadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int index = assignmentDropdown.getSelectedIndex();
                String file = filenames.get(index);
                Blob f_data = fileData.get(index);
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new File(file));
                int userSelection = fileChooser.showSaveDialog(f);
                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    File destinationFile = fileChooser.getSelectedFile();
                    try (InputStream inputStream = f_data.getBinaryStream();
                         FileOutputStream outputStream = new FileOutputStream(destinationFile)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                        }
                        JOptionPane.showMessageDialog(f, "File downloaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(f, "Error downloading file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new Student(std);
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

class SubmitAssignment {
    public static boolean updateSubmissionCount(int assignmentId, JFrame frame) {
        try (Connection conn = Connectivity.connectingToDatabase()) {
            String query = "UPDATE uploadedassignments SET submission_count = submission_count + 1 WHERE assignment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, assignmentId);
                int rowsAffected = stmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error updating submission count: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    SubmitAssignment(int id, int assignment_id, int c_id, String c_name) {
        JFrame f = new JFrame("Submit Assignment");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("Submit Assignment", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton uploadButton = new JButton("Upload Assignment");
        uploadButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        uploadButton.setBackground(Color.GREEN);
        uploadButton.setForeground(Color.WHITE);
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        backButton.setBackground(Color.ORANGE);
        backButton.setForeground(Color.WHITE);
        buttonPanel.add(uploadButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel);

        uploadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                LocalDate currentDate = LocalDate.now();
                java.sql.Date currentSqlDate = java.sql.Date.valueOf(currentDate);
                JFileChooser fc = new JFileChooser();
                int selection = fc.showOpenDialog(f);
                if (selection == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fc.getSelectedFile();
                    String fileName = selectedFile.getName();
                    try (FileInputStream fis = new FileInputStream(selectedFile)) {
                        Connection conn = Connectivity.connectingToDatabase();
                        String query = "INSERT INTO studentsubmissions (id, assignment_id, submission_date, file_data) VALUES (?, ?, ?, ?)";
                        PreparedStatement pstmt = conn.prepareStatement(query);
                        pstmt.setInt(1, id);
                        pstmt.setInt(2, assignment_id);
                        pstmt.setDate(3, currentSqlDate);
                        pstmt.setBinaryStream(4, fis, (int) selectedFile.length());
                        pstmt.executeUpdate();
                        SubmitAssignment.updateSubmissionCount(assignment_id, f);
                        JOptionPane.showMessageDialog(f, "File uploaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        conn.close();
                        new ShowAssignmentsForStudent(c_id, c_name, id);
                        f.dispose();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(f, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ShowAssignmentsForStudent(c_id, c_name, id);
                f.dispose();
            }
        });

        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
}

public class project {
    public static void main(String args[]) {
        new Login();
    }
}
