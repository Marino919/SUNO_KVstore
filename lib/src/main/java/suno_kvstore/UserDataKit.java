package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class UserDataKit extends CommunicationKit{
    private SocketChannel serverChannel = null;
    private UserDataFile fileType = null;

    public SocketChannel getServerChannel() {
        return serverChannel;
    }
    public void setServerChannel(SocketChannel serverChannel) {
        this.serverChannel = serverChannel;
    }
    public UserDataFile getFileType() {
        return fileType;
    }
    public void setFileType(UserDataFile fileString) {
        this.fileType = fileString;
    }

    public UserDataKit(SocketChannel serverChannel, UserDataFile userFileType) {
        this.serverChannel = serverChannel;
        this.fileType = userFileType;
        this.bufferPair = new ByteBufferPair();
    }


    public String load() throws IOException {
        return load(serverChannel);
    }

    public void send(String string) throws IOException {
        send(string, serverChannel);
    }

    public String modifyString(String string) {
        return string;
    }
}
