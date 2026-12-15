package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class UserBridgingKit extends BridgingKit{
    private final User user;
    private final UserPasswordKit userPasswordKit;

    public User getUser() {
        return user;
    }
    public UserBridgingKit(SocketChannel primaryChannel, SocketChannel secondaryChannel, SocketChannel userPasswordChannel) {
        super(primaryChannel, secondaryChannel);
        this.user = new User();
        this.userPasswordKit = new UserPasswordKit(userPasswordChannel);
    }

    @Override
    public void bridge() throws IOException {
        String message = load();
        if (user.isLoggedIn()) {
            String newString = modifyString(message);
            send(newString);

        } else if (message.startsWith("REGISTER") && !user.isLoggedIn()) {

            String[] words = message.split(" ");
            String username;
            String newPassword;
            try {
                username = words[1];
                newPassword = words[2];
            } catch (IndexOutOfBoundsException e) {
                System.err.println("INVALID request");
                return;
            }
            String password = userPasswordKit.getPasswordFor(username);
            if (password == null && newPassword.length() >= 8) {
                boolean successfulRegister = userPasswordKit.setPassword(username, newPassword);
                if (!successfulRegister) throw new IOException("REGISTER FAILED for user " + username);
            }

        }else if (message.startsWith("LOGIN") && !user.isLoggedIn()) {

            String[] words = message.split(" ");
            String username = words[1];
            String requestedPassword = words[2];
            String password = userPasswordKit.getPasswordFor(username);
            if (password.equals(requestedPassword)) {
                user.logIn();
            }
        }
    }
}
