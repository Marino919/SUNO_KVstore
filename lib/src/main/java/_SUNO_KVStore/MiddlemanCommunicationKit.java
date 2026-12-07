package _SUNO_KVStore;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class MiddlemanCommunicationKit {
	private SocketChannel clientChannel;
	private SocketChannel serverChannel;
	private ByteBufferQuad bufferQuad;
	public MiddlemanCommunicationKit(SocketChannel clientChannel, SocketChannel serverChannel) {
		this.clientChannel = clientChannel;
		this.serverChannel = serverChannel;
		this.bufferQuad = new ByteBufferQuad();
	}
	public SocketChannel getClientChannel() {
		return clientChannel;
	}
	public SocketChannel getServerChannel() {
		return serverChannel;
	}
	public ByteBufferQuad getBufferQuad() {
		return bufferQuad;
	}
	
	protected String load(SocketChannel fromChannel, ByteBuffer incomingBuf) throws IOException{
		int bytesRead = fromChannel.read(incomingBuf);
		String requestedCommand = null;
		
		if (bytesRead == -1) {
			throw new IOException("Client disconnected");
		} else {
			
			//TODO: get command from the client incoming buffer
			byte[] buf = incomingBuf.array();
			int end = incomingBuf.position();
			int indexEnd = -1;
			for (int i =0; i < end; i++) {
				if (buf[i] == '\n') {
					indexEnd = i;
					break;
				}
			}
			
			if (indexEnd == -1 && !incomingBuf.hasRemaining()) {
				clientChannel.close();
			}
			
			requestedCommand = new String(buf, 0, indexEnd, StandardCharsets.UTF_8);
			incomingBuf.flip();
			incomingBuf.position(indexEnd + 1);
			incomingBuf.compact();
		}
		return requestedCommand;
	}
	
	protected void send(String string, SocketChannel outChannel, ByteBuffer outgoingBuf) throws IOException {
		if (string == null) return;
		outgoingBuf.put(string.getBytes());
		outgoingBuf.flip();
		int sentBytes = 0;  
		sentBytes += serverChannel.write(outgoingBuf);
		while(sentBytes < string.length()) {
			sentBytes += serverChannel.write(outgoingBuf);
		}
		outgoingBuf.compact();
	}
	
	public String loadCommand() throws IOException {
		return load(clientChannel, bufferQuad.getClientBuffer().getIncomingBuffer());
	}
	public String loadResponse() throws IOException {
		return load(serverChannel, bufferQuad.getEngineServerBuffer().getIncomingBuffer());
	}
	
	public void engineSend(String requestedCommand) throws IOException{
		send(requestedCommand, serverChannel, bufferQuad.getEngineServerBuffer().getOutgoingBuffer());
	}
	
	public void clientSend(String response) throws IOException{
		send(response, clientChannel, bufferQuad.getClientBuffer().getOutgoingBuffer());
	}
	
}
