package suno_kvstore;

import java.net.ServerSocket;
import java.nio.file.Path;

public class UserDataKit {
    private ServerSocket serverChannel = null;
    private UserDataFile fileType = null;

    public ServerSocket getServerChannel() {
        return serverChannel;
    }
    public void setServerChannel(ServerSocket serverChannel) {
        this.serverChannel = serverChannel;
    }
    public UserDataFile getFileType() {
        return fileType;
    }
    public void setFileType(UserDataFile fileString) {
        this.fileType = fileString;
    }

    public UserDataKit(ServerSocket serverChannel, UserDataFile userFileType) {
        this.serverChannel = serverChannel;
        this.fileType = userFileType;
    }
}
