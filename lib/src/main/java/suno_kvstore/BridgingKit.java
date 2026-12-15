package suno_kvstore;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class BridgingKit extends CommunicationKit{

	/**
	 * Sends data from primary to secondary channel.
	 * 
	 */
	final private SocketChannel primaryChannel;
	final private SocketChannel secondaryChannel;
	
	public SocketChannel getPrimaryChannel() {
		return primaryChannel;
	}
	public SocketChannel getSecondaryChannel() {
		return secondaryChannel;
	}
	
	public BridgingKit(SocketChannel primaryChannel, SocketChannel secondaryChannel) {
		this.primaryChannel = primaryChannel;
		this.secondaryChannel = secondaryChannel;
		this.bufferPair = new ByteBufferPair();
	}

	public String addUsername(String string, String username) {
		if (string == null || username == null) return null;
		else if (string.startsWith("OPEN ")) {
			//System.out.println("The string will be fine");
			return string.substring(0, 5) + username + "_" + string.substring(5);
		}
		return string;

	}

	public String modifyString(String string) {
		if (string.startsWith("OPEN ") && !string.contains("User_files/")) {
			try {
				if (string.contains(UserDataFile.USER_PASSWORD_FILE.pathString())
					|| string.contains(UserDataFile.USER_LOGGED_IN_FILE.pathString())) return string.substring(0, 5);
				if ( string.substring(5).length()  >  "".length() ) {
					return string.substring(0, 5) + "User_files/" + string.substring(5);
				}
				return string;
			} catch (IndexOutOfBoundsException e) {
				return string;
			}
		}
		return string;
	}

	protected String load() throws IOException{
		return load(primaryChannel);
	}
	
	protected void send(String string) throws IOException  {
		send(string, secondaryChannel);
	}

	public void bridge() throws IOException {
		String message = load();
		send(message);
	}

}
