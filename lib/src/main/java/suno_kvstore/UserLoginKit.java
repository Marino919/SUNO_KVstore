package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class UserLoginKit extends UserDataKit{

    public UserLoginKit(SocketChannel serverChannel) throws IOException {
        super(serverChannel);
    }

    public void open() throws IOException{
        sendAndAwait("OPEN server_files/user_logged_in\n", "OK");
    }

    @Override
    String modifyString(String string) {return string;}
}
