package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class UserPasswordKit extends CommunicationKit{
    private SocketChannel serverChannel = null;

    public SocketChannel getServerChannel() {
        return serverChannel;
    }
    public UserPasswordKit(SocketChannel serverChannel) {
        this.serverChannel = serverChannel;
        this.bufferPair = new ByteBufferPair();
    }

    public String modifyString(String string) {
        return string;
    }

    public boolean open() throws IOException{
        send("OPEN server_files/user_password\n", serverChannel);
        return true;
    }

    public String getPasswordFor(String username) throws IOException{
        String request = "GET " + username + "\n";
        System.out.println("request -> " + request);
        send(request, serverChannel);
        String response = load(serverChannel);
        System.out.println("response -> " + response);
        if (response.startsWith("VALUE")) {
            String[] words =  response.split(" ");
            return words[1];
        }
        return null;
    }

    public boolean setPassword(String username, String password) throws IOException{
        String request = "PUT " + username + " " + password;
        send(request, serverChannel);
        String response = load(serverChannel);
        return response.startsWith("OK");
    }
}
