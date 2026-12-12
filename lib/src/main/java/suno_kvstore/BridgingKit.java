package suno_kvstore;

import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class BridgingKit {

	/**
	 * Sends data from primary to secondary channel.
	 * 
	 */
	private SocketChannel primaryChannel;
	private SocketChannel secondaryChannel;
	private ByteBufferPair bufferPair;
	
	public SocketChannel getPrimaryChannel() {
		return primaryChannel;
	}
	public SocketChannel getSecondaryChannel() {
		return secondaryChannel;
	}
	
	public ByteBufferPair getBufferPair() {
		return bufferPair;
	}
	
	public BridgingKit(SocketChannel primaryChannel, SocketChannel secondaryChannel) {
		this.primaryChannel = primaryChannel;
		this.secondaryChannel = secondaryChannel;
		this.bufferPair = new ByteBufferPair();
	}

	static String modifyString(String string) {
		if (string.startsWith("OPEN ")) {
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
		String loadedString = null;
		int zeroCount = 0;
		ByteBuffer incomingBuf = bufferPair.getIncomingBuffer();
		while(incomingBuf.hasRemaining() && zeroCount < 3) {
			int bytesRead = primaryChannel.read(incomingBuf);
			System.out.println("Bytes Read: " + bytesRead);
			if (bytesRead == -1) {
				throw new EOFException("Primary disconnected");
			}
			if (bytesRead == 0)zeroCount++;
		}
		
		byte[] buf = incomingBuf.array();
		int endPos = -1;
		for(int i =0; i < incomingBuf.position(); i++) {
			if (buf[i] == '\n') {
				endPos = i+1;
				break;
			}
		}
		
		if (endPos == -1) {
			if (incomingBuf.position() == incomingBuf.capacity()) {
				secondaryChannel.close();
				primaryChannel.close();
			}
			return null;
		}
		
		loadedString = new String(buf, 0, endPos);
		
		incomingBuf.flip();
		incomingBuf.position(endPos);
		incomingBuf.compact();
		return loadedString;
	}
	
	protected void send(String string) throws IOException  {
		if (string == null) return;
		String modifiedString = modifyString(string);

		ByteBuffer outgoingBuf = bufferPair.getOutgoingBuffer();
		outgoingBuf.clear();
		outgoingBuf.put(modifiedString.getBytes(StandardCharsets.UTF_8));
		outgoingBuf.flip();
		int counter = 0;
		while(outgoingBuf.hasRemaining() && counter < 3 ) {
			int bytesWritten = secondaryChannel.write(outgoingBuf);
			if (bytesWritten == 0) {
				counter++;
			}
		}
		outgoingBuf.clear();
	}
	
	public void bridge() throws IOException {
		String message = load();
		send(message);
	}
	
}
