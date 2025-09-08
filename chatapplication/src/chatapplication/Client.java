package chatapplication;


	// Client.java
	import java.io.*;
	import java.net.*;
	import java.util.Scanner;

	public class Client {
	    public static void main(String[] args) throws Exception {
	        String serverAddress = "localhost"; // Connect to the local server
	        int port = 9001; // Same port as the server
	        Socket socket = new Socket(serverAddress, port);
	        System.out.println("Connected to the chat server. Type your messages.");

	        // Create a thread for receiving messages from the server
	        new Thread(() -> {
	            try {
	                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
	                String message;
	                while ((message = in.readLine()) != null) {
	                    System.out.println(message);
	                }
	            } catch (IOException e) {
	                System.out.println("Connection to server lost.");
	            }
	        }).start();

	        // Main thread for sending messages to the server
	        try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
	             Scanner scanner = new Scanner(System.in)) {
	            String userInput;
	            while (scanner.hasNextLine()) {
	                userInput = scanner.nextLine();
	                out.println(userInput);
	            }
	        } finally {
	            socket.close();
	        }
	    }
	}

