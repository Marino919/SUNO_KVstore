package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class UserPasswordKit extends UserDataKit{

    public UserPasswordKit(SocketChannel serverChannel) throws IOException {
        super(serverChannel);
    }

    public void open() throws IOException{
        sendAndAwait("OPEN server_files/user_password\n", "OK");
    }

    public String getPasswordFor(String username) throws IOException{
        String request = "GET " + username + "\n";
        //System.out.print("request -> " + request);
        String response = sendAndAwait(request, "VALUE");
        if (response != null) return response.substring(6).trim();
        //System.out.print(".....response -> " + response + "\n");
        return response;

    }

    public boolean setPassword(String username, String password) throws IOException{
        String request = "PUT " + username + " " + password + "\n";
        String response = sendAndAwait(request, "OK");
        return response != null;
    }

    @Override
    String modifyString(String string) { return string;}

}
