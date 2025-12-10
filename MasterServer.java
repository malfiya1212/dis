import java.io.*;
import java.net.*;

public class MasterServer {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server started on port 5000, waiting for client...");

        Socket clientSocket = serverSocket.accept();
        System.out.println("Client connected!");

        BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true); // auto-flush
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        int taskNumber = 1;
        while (true) {
            System.out.print("Enter task " + taskNumber + " (or type 'exit' to stop): ");
            String task = userInput.readLine();

            // Tell client to stop
            if (task.equalsIgnoreCase("exit")) {
                out.println("exit");
                break;
            }

            // Send task to client
            out.println(task);

            // Receive result from client
            String result = in.readLine();
            System.out.println("Result of Task " + taskNumber + ": " + result);

            taskNumber++;
        }

        clientSocket.close();
        serverSocket.close();
        System.out.println("All tasks completed.");
    }
}
