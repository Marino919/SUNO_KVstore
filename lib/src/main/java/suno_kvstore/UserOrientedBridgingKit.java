package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class UserOrientedBridgingKit extends BridgingKit{
    private final User user;
    private final UserPasswordKit userPasswordKit;
    private final UserLoginKit userLoginKit;

    public UserOrientedBridgingKit(SocketChannel primaryChannel, SocketChannel secondaryChannel, SocketChannel userPasswordChannel, SocketChannel userLoggedInChannel) throws IOException{
        super(primaryChannel, secondaryChannel);
        this.user = new User();
        this.userPasswordKit = new UserPasswordKit(userPasswordChannel);
        this.userLoginKit = new UserLoginKit(userLoggedInChannel);
    }

    public String addUsername(String string, String username) {
        if (string == null || username == null) return null;
        else if (string.startsWith("OPEN ")) {
            //System.out.println("The string will be fine");
            return string.substring(0, 5) + username + "_" + string.substring(5);
        }
        return string;

    }

    @Override
    public void bridge() throws IOException {
        String message = load();
        if (user.isLoggedIn()) {
            String newMessage = addUsername(message, user.getUsername());
            //System.out.println("Sending to SERVER: " + newMessage);
            send(newMessage);

        } else if (message.startsWith("REGISTER") && !user.isLoggedIn()) {

            String[] words = message.split(" ");
            String username;
            String newPassword;
            try {
                username = words[1];
                newPassword = words[2].trim();
            } catch (IndexOutOfBoundsException e) {
                send("Invalid request!\n", getPrimaryChannel());
                return;
            }
            System.out.print("Registering user: " + username + "... ");
            String password = userPasswordKit.getPasswordFor(username);
            if (password == null && newPassword.length() >= 8) {
                boolean successfulRegister = userPasswordKit.setPassword(username, newPassword);
                if (!successfulRegister) {
                    System.out.print("FAILED!\n");
                    throw new IOException("REGISTER FAILED for user " + username);
                }
                send("Registration successfully finished!\n", getPrimaryChannel());
                System.out.print("DONE\n");
            }

        }else if (message.startsWith("LOGIN") && !user.isLoggedIn()) {

            String[] words = message.split(" ");
            String username;
            String requestedPassword;
            try {
                username = words[1];
                requestedPassword = words[2].trim();
            } catch (IndexOutOfBoundsException e) {
                System.out.println("INVALID request: " + message + " \n");
                return;
            }
            System.out.print("Logging in user: " + username + " with password " + requestedPassword + "... ");
            String password = userPasswordKit.getPasswordFor(username);
            if (password == null) {
                System.out.print("FAILED!\n");
                throw new IOException("This account is not registered");
            }

            if (password.equals(requestedPassword)) {
                //System.out.println("The passwords are the same!");
                user.setUsername(username);
                user.logIn();
                userLoginKit.sendAndAwait("PUT " + username + " true\n", "OK");
                send("Login successfully finished!\n", getPrimaryChannel());
                System.out.print("DONE\n");
            }
        }
    }
}
