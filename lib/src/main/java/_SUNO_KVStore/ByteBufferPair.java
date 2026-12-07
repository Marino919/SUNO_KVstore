package _SUNO_KVStore;

import java.nio.ByteBuffer;

public class ByteBufferPair {
	private ByteBuffer incomingBuffer;
	private ByteBuffer outgoingBuffer;
	
	public ByteBufferPair() {
		incomingBuffer = ByteBuffer.allocate(1024);
		outgoingBuffer = ByteBuffer.allocate(1024);
	}

	public ByteBuffer getIncomingBuffer() {
		return incomingBuffer;
	}

	public ByteBuffer getOutgoingBuffer() {
		return outgoingBuffer;
	}
}
