package Login;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;

public class Client extends JFrame {
    private static final String SERVER = "localhost";
    private static final int PORT = 5000;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel resultLabel;

    public Client() {
        setTitle("Login Client");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Căn giữa màn hình

        // Panel chính
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Các thành phần
        JLabel userLabel = new JLabel("Username:");
        usernameField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        resultLabel = new JLabel("", SwingConstants.CENTER);

        // Thêm sự kiện cho nút Login
        loginButton.addActionListener(e -> login());

        // Thêm vào panel
        panel.add(userLabel);
        panel.add(usernameField);
        panel.add(passLabel);
        panel.add(passwordField);
        panel.add(new JLabel()); // chừa trống
        panel.add(loginButton);

        // Gắn panel và label kết quả vào frame
        add(panel, BorderLayout.CENTER);
        add(resultLabel, BorderLayout.SOUTH);
    }

    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try (
            Socket socket = new Socket(SERVER, PORT);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        ) {
            // Gửi thông tin đăng nhập
            out.println(username + ":" + password);

            // Nhận phản hồi
            String response = in.readLine();
            if ("SUCCESS".equals(response)) {
                resultLabel.setText("✅ Login successful!");
                resultLabel.setForeground(Color.GREEN);
            } else {
                resultLabel.setText("❌ Login failed!");
                resultLabel.setForeground(Color.RED);
            }
        } catch (IOException ex) {
            resultLabel.setText("⚠️ Cannot connect to server");
            resultLabel.setForeground(Color.ORANGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Client().setVisible(true);
        });
    }
}
