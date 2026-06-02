import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import javax.crypto.Cipher;

public class RSADecrypt {
    public static final int PORT = 8080;
    public static final String ALGORITHM = "RSA";

    public static void main(String[] args) {
        System.out.println("Starting the Double-Decryption Receiver (Server)...");

        try {
            // Load the necessary keys
            PrivateKey receiverPrivate = loadPrivateKey("receiver_private.key");
            PublicKey senderPublic = loadPublicKey("sender_public.key");
            System.out.println("Keys loaded. Waiting for connection on port " + PORT + "...");

            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                Socket socket = serverSocket.accept();
                System.out.println("Sender connected!");

                DataInputStream dataIn = new DataInputStream(socket.getInputStream());
                int length = dataIn.readInt();
                byte[] doubleEncryptedBytes = new byte[length];
                dataIn.readFully(doubleEncryptedBytes);

                System.out.println("\n--- Incoming Double-Encrypted Transmission ---");
                System.out.println("Ciphertext received (Base64): " + Base64.getEncoder().encodeToString(doubleEncryptedBytes));

                // Layer 1: Decrypt outer shell with Receiver's Private Key
                Cipher cipher1 = Cipher.getInstance(ALGORITHM);
                cipher1.init(Cipher.DECRYPT_MODE, receiverPrivate);
                byte[] singleEncryptedBytes = cipher1.doFinal(doubleEncryptedBytes);

                // Layer 2: Decrypt inner shell (verify signature) with Sender's Public Key
                Cipher cipher2 = Cipher.getInstance(ALGORITHM);
                cipher2.init(Cipher.DECRYPT_MODE, senderPublic);
                byte[] finalDecryptedBytes = cipher2.doFinal(singleEncryptedBytes);

                String plaintext = new String(finalDecryptedBytes, "UTF-8");
                System.out.println("Plaintext after double decryption: " + plaintext);
                System.out.println("----------------------------------------------\n");
            }
        } catch (Exception e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }

    private static PrivateKey loadPrivateKey(String filename) throws Exception {
        try (FileInputStream fis = new FileInputStream(filename); ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (PrivateKey) ois.readObject();
        }
    }
    private static PublicKey loadPublicKey(String filename) throws Exception {
        try (FileInputStream fis = new FileInputStream(filename); ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (PublicKey) ois.readObject();
        }
    }
}