package chatapplication;


	// Server.java
	import java.io.*;
	import java.net.*;
	import java.util.*;

	public class Server {

	    private static Set<PrintWriter> clientWriters = new HashSet<>();

	    public static void main(String[] args) throws Exception {
	        System.out.println("The chat server is running...");
	        int port = 9001; // You can choose any available port
	        ServerSocket listener = new ServerSocket(port);
	        try {
	            while (true) {
	                // Accept new client connection and start a handler thread
	                new ClientHandler(listener.accept()).start();
	            }
	        } finally {
	            listener.close();
	        }
	    }

	    private static class ClientHandler extends Thread {
	        private Socket socket;
	        private PrintWriter out;

	        public ClientHandler(Socket socket) {
	            this.socket = socket;
	        }

	        public void run() {
	            try {
	                // Get I/O streams for the socket
	                InputStream input = socket.getInputStream();
	                OutputStream output = socket.getOutputStream();
	                BufferedReader in = new BufferedReader(new InputStreamReader(input));
	                out = new PrintWriter(output, true);

	                // Add the new client's writer to the set
	                synchronized (clientWriters) {
	                    clientWriters.add(out);
	                }

	                String message;
	                while ((message = in.readLine()) != null) {
	                    System.out.println("Received: " + message);
	                    // Broadcast the message to all clients
	                    for (PrintWriter writer : clientWriters) {
	                        writer.println(message);
	                    }
	                }
	            } catch (IOException e) {
	                System.out.println("Client disconnected: " + e.getMessage());
	            } finally {
	                // Remove the client's writer and close the socket
	                if (out != null) {
	                    synchronized (clientWriters) {
	                        clientWriters.remove(out);
	                    }
	                }
	                try {
	                    socket.close();
	                } catch (IOException e) {
	                    System.out.println("Error closing socket: " + e.getMessage());
	                }
	            }
	        }
	    }
	}

