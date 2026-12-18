package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class UserLoginKit extends UserDataKit{

    public UserLoginKit(SocketChannel serverChannel) throws IOException {
        super(serverChannel);
    }

    public void open() throws IOException{
        sendCommand("OPEN server_files/user_logged_in\n", "OK");
    }

    @Override
    String modifyString(String string) {return string;}
}
