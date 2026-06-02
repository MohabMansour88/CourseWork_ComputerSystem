import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Cipher;

public class RSAEncrypt {
    private static final Logger logger = Logger.getLogger(RSAEncrypt.class.getName());
    public static final String HOST = "localhost";
    public static final int PORT = 8080;
    public static final String ALGORITHM = "RSA";

    public static void main(String[] args) {
        System.out.println("Starting the Double-Encryption Sender (Client)...");
        String nameToSend = "MohabMoham";

        try {
            // Load the necessary keys
            PrivateKey senderPrivate = loadPrivateKey("sender_private.key");
            PublicKey receiverPublic = loadPublicKey("receiver_public.key");

            System.out.println("\n--- Outgoing Double-Encrypted Transmission ---");
            System.out.println("Plaintext before encryption: " + nameToSend);

            // Layer 1: Encrypt (Sign) with Sender's Private Key
            Cipher cipher1 = Cipher.getInstance(ALGORITHM);
            cipher1.init(Cipher.ENCRYPT_MODE, senderPrivate);
            byte[] singleEncryptedBytes = cipher1.doFinal(nameToSend.getBytes("UTF-8"));

            // Layer 2: Encrypt with Receiver's Public Key
            Cipher cipher2 = Cipher.getInstance(ALGORITHM);
            cipher2.init(Cipher.ENCRYPT_MODE, receiverPublic);
            byte[] doubleEncryptedBytes = cipher2.doFinal(singleEncryptedBytes);

            System.out.println("Message successfully double-encrypted.");

            System.out.println("Connecting to server...");
            try (Socket socket = new Socket(HOST, PORT);
                 DataOutputStream dataOut = new DataOutputStream(socket.getOutputStream())) {

                dataOut.writeInt(doubleEncryptedBytes.length);
                dataOut.write(doubleEncryptedBytes);
                dataOut.flush();

                System.out.println("Data sent successfully!");
                System.out.println("----------------------------------------------\n");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Sender Error occurred.", e);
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