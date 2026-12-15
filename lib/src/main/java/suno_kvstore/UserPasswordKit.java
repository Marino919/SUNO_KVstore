package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class UserPasswordKit extends CommunicationKit{
    private SocketChannel serverChannel = null;
    private Selector selector = null;
    private SelectionKey key = null;

    public SocketChannel getServerChannel() {
        return serverChannel;
    }
    public Selector getSelector() {
        return selector;
    }
    public SelectionKey getKey() {
        return key;
    }
    public UserPasswordKit(SocketChannel serverChannel) throws IOException{
        this.serverChannel = serverChannel;
        this.bufferPair = new ByteBufferPair();
        this.selector = Selector.open();
        register();
    }

    private void register() throws IOException{
        key = serverChannel.register(selector, SelectionKey.OP_READ);
    }

    public String modifyString(String string) {
        return string;
    }

    private String sendCommand(String string, String expected_response) throws IOException{
        send(string, serverChannel);
        //System.out.println("Sending command " + string);
        while (true) {
            try {
                selector.select(5000);
            } catch(IOException e) {
                throw new Error("selector not working");
            }
            Set<SelectionKey> activeClientKeysSet = selector.selectedKeys();
            Iterator<SelectionKey> activeKeysIt = activeClientKeysSet.iterator();
            while (activeKeysIt.hasNext()) {
                SelectionKey currentKey = activeKeysIt.next();
                activeKeysIt.remove();
                if (currentKey == key && currentKey.isReadable()) {
                    String response = load(serverChannel);
                    if (response == null) continue;
                    //System.out.println("The response is: " + response);
                    if (response.startsWith(expected_response)){
                        return response;
                    } else {
                        return null;
                    }
                }
            }
        }
    }

    public void open() throws IOException{
        sendCommand("OPEN server_files/user_password\n", "OK");
    }

    public String getPasswordFor(String username) throws IOException{
        String request = "GET " + username + "\n";
        //System.out.print("request -> " + request);
        String response = sendCommand(request, "VALUE");
        if (response != null) return response.substring(6).trim();
        //System.out.print(".....response -> " + response + "\n");
        return response;

    }

    public boolean setPassword(String username, String password) throws IOException{
        String request = "PUT " + username + " " + password + "\n";
        String response = sendCommand(request, "OK");
        return response != null;
    }
}
