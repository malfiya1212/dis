import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class WorkerClientGUI extends JFrame {

    private JTextArea logArea;
    private JLabel taskLabel;
    private JLabel resultLabel;
    private JButton disconnectBtn;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public WorkerClientGUI() {
        setTitle("Worker Client");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // TOP PANEL: Task + Result
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        taskLabel = new JLabel("Task: (waiting...)", SwingConstants.LEFT);
        resultLabel = new JLabel("Result: (waiting...)", SwingConstants.LEFT);

        taskLabel.setFont(new Font("Arial", Font.BOLD, 16));
        resultLabel.setFont(new Font("Arial", Font.BOLD, 16));

        infoPanel.add(taskLabel);
        infoPanel.add(resultLabel);

        add(infoPanel, BorderLayout.NORTH);

        // CENTER: Log area
        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        add(scrollPane, BorderLayout.CENTER);

        // BOTTOM: Disconnect Button
        disconnectBtn = new JButton("Disconnect");
        disconnectBtn.addActionListener(e -> closeConnection());
        add(disconnectBtn, BorderLayout.SOUTH);

        setVisible(true);

        // Start connection thread
        new Thread(this::connectToServer).start();
    }

    private void connectToServer() {
        appendLog("Client started, waiting for server...");

        while (true) {
            try {
                socket = new Socket("localhost", 5000);
                break;
            } catch (Exception e) {
                appendLog("Waiting for server...");
                try {
                    Thread.sleep(1000);
                } catch (Exception ignored) {
                }
            }
        }

        appendLog("Connected to server!");

        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            while (true) {
                String task = in.readLine();
                if (task == null || task.equalsIgnoreCase("exit")) {
                    appendLog("Server closed connection.");
                    break;
                }

                appendLog("Received task: " + task);
                setTaskText(task);

                String result = executeTask(task);

                appendLog("Sending result: " + result);
                setResultText(result);

                out.println(result);
            }

        } catch (Exception ex) {
            appendLog("Error: " + ex.getMessage());
        }

        closeConnection();
    }

    private void appendLog(String msg) {
        SwingUtilities.invokeLater(() -> logArea.append(msg + "\n"));
    }

    private void setTaskText(String task) {
        SwingUtilities.invokeLater(() -> taskLabel.setText("Task: " + task));
    }

    private void setResultText(String result) {
        SwingUtilities.invokeLater(() -> resultLabel.setText("Result: " + result));
    }

    private void closeConnection() {
        try {
            if (socket != null)
                socket.close();
        } catch (Exception ignored) {
        }

        appendLog("Disconnected.");
    }

    // --------------------------
    // Your task execution logic
    // --------------------------
    private String executeTask(String task) {
        task = task.trim().toLowerCase();
        try {
            if (task.startsWith("add")) {
                String[] parts = task.replaceAll("[^0-9 ]", "").split(" ");
                int sum = 0;
                for (String num : parts)
                    if (!num.isEmpty())
                        sum += Integer.parseInt(num);
                return String.valueOf(sum);

            } else if (task.startsWith("subtract")) {
                String[] parts = task.replaceAll("[^0-9 ]", "").split(" ");
                int result = Integer.parseInt(parts[0]) - Integer.parseInt(parts[1]);
                return String.valueOf(result);

            } else if (task.startsWith("mul") || task.startsWith("multiply")) {
                String[] parts = task.replaceAll("[^0-9 ]", "").split(" ");
                int result = 1;
                for (String num : parts)
                    if (!num.isEmpty())
                        result *= Integer.parseInt(num);
                return String.valueOf(result);

            } else if (task.startsWith("divide")) {
                String[] parts = task.replaceAll("[^0-9 ]", "").split(" ");
                if (Integer.parseInt(parts[1]) == 0)
                    return "Error: divide by zero";
                return String.valueOf(Integer.parseInt(parts[0]) / Integer.parseInt(parts[1]));

            } else if (task.startsWith("change uppercase")) {
                return task.substring(task.indexOf("uppercase") + 10).toUpperCase();

            } else if (task.startsWith("change lowercase")) {
                return task.substring(task.indexOf("lowercase") + 10).toLowerCase();

            } else if (task.startsWith("reverse")) {
                String text = task.substring(8);
                return new StringBuilder(text).reverse().toString();

            } else if (task.startsWith("count")) {
                String text = task.substring(6);
                return String.valueOf(text.replace(" ", "").length());

            } else if (task.startsWith("cont")) {
                String text = task.substring(5).trim();
                if (text.isEmpty())
                    return "0";
                return String.valueOf(text.split("\\s+").length);

            } else {
                return task;
            }
        } catch (Exception e) {
            return "Error executing task";
        }
    }

    public static void main(String[] args) {
        new WorkerClientGUI();
    }
}
