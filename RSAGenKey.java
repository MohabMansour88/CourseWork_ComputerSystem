import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RSAGenKey {
    private static final Logger logger = Logger.getLogger(RSAGenKey.class.getName());

    public static final String ALGORITHM = "RSA";
    public static final int KEY_SIZE = 2048;

    public static void main(String[] args) {
        System.out.println("Starting Double RSA Key Generation...");
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance(ALGORITHM);

            // 1. Generate Receiver's Key Pair (LARGER KEY: 4096-bit)
            System.out.println("Generating Receiver keys (4096-bit)...");
            keyGen.initialize(4096);
            KeyPair receiverPair = keyGen.generateKeyPair();
            saveKey("receiver_public.key", receiverPair.getPublic());
            saveKey("receiver_private.key", receiverPair.getPrivate());

            // 2. Generate Sender's Key Pair (STANDARD KEY: 2048-bit)
            System.out.println("Generating Sender keys (2048-bit)...");
            keyGen.initialize(2048);
            KeyPair senderPair = keyGen.generateKeyPair();
            saveKey("sender_public.key", senderPair.getPublic());
            saveKey("sender_private.key", senderPair.getPrivate());

            System.out.println("\nKey generation complete! 4 new files created.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error generating keys.", e);
        }
    }

    private static void saveKey(String fileName, Object key) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(fileName);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(key);
            System.out.println("Saved: " + fileName);
        }
    }
}