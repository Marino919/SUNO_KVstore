package _SUNO_KVStore;

public class ByteBufferQuad {
	private ByteBufferPair clientBuffer;
	private ByteBufferPair engineServerBuffer;
	
	public ByteBufferQuad() {
		clientBuffer = new ByteBufferPair();
		engineServerBuffer = new ByteBufferPair();
	}

	public ByteBufferPair getClientBuffer() {
		return clientBuffer;
	}

	public ByteBufferPair getEngineServerBuffer() {
		return engineServerBuffer;
	}
}
