package Login;

import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class Server {
    private static final int PORT = 5000;
    private static final String USER_FILE = "users.csv";
    private static Map<String, String> users = new HashMap<>();

    public static void main(String[] args) {
        ensureUserFileExists(USER_FILE);   // Tạo file nếu chưa có
        loadUsersFromFile(USER_FILE);      // Đọc user từ file

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("✅ Server đang chạy trên cổng " + PORT + "...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Kết nối từ: " + socket.getInetAddress());

                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Nếu chưa có users.csv thì tạo file mặc định
    private static void ensureUserFileExists(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                pw.println("admin,123");
                pw.println("user1,pass1");
                pw.println("student,abc");
                System.out.println("⚠️ Chưa có file users.csv, đã tạo mới với 3 user mặc định.");
            } catch (IOException e) {
                System.out.println("Lỗi khi tạo file users.csv: " + e.getMessage());
            }
        }
    }

    // Đọc user từ file CSV
    private static void loadUsersFromFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    users.put(parts[0].trim(), parts[1].trim());
                }
            }
            System.out.println("📂 Đã load " + users.size() + " user từ file.");
        } catch (IOException e) {
            System.out.println("Không đọc được file user: " + e.getMessage());
        }
    }

    // Xử lý client
    static class ClientHandler implements Runnable {
        private Socket socket;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            ) {
                String request = in.readLine();
                System.out.println("Client gửi: " + request);

                if (request != null && request.contains(":")) {
                    String[] parts = request.split(":", 2);
                    String username = parts[0];
                    String password = parts[1];

                    if (users.containsKey(username) && users.get(username).equals(password)) {
                        out.println("SUCCESS");
                        System.out.println("✅ Đăng nhập thành công: " + username);
                    } else {
                        out.println("FAIL");
                        System.out.println("❌ Đăng nhập thất bại: " + username);
                    }
                } else {
                    out.println("FAIL");
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }
}
