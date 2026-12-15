package suno_kvstore;

import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public abstract class CommunicationKit {
    protected ByteBufferPair bufferPair = null;

    public ByteBufferPair getBufferPair() {
        return bufferPair;
    }

    protected String load(SocketChannel sc) throws IOException {
        String loadedString = null;
        int zeroCount = 0;
        ByteBuffer incomingBuf = bufferPair.getIncomingBuffer();
        while(incomingBuf.hasRemaining() ) {
            if (zeroCount > 500) throw new IOException("FAILED: load because of infinite zero bytes read, caused by layer not sending newline to the engine, and then expecting a reply, but the reply will not come untill the newline is sent");
            int bytesRead = sc.read(incomingBuf);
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
                sc.close();
            }
            return null;
        }

        loadedString = new String(buf, 0, endPos);

        incomingBuf.flip();
        incomingBuf.position(endPos);
        incomingBuf.compact();
        return loadedString;
    }

    protected void send(String string, SocketChannel sc) throws IOException {
        if (string == null) return;
        String modifiedString = modifyString(string);
        ByteBuffer outgoingBuf = bufferPair.getOutgoingBuffer();
        outgoingBuf.clear();
        outgoingBuf.put(modifiedString.getBytes(StandardCharsets.UTF_8));
        outgoingBuf.flip();
        int counter = 0;
        while(outgoingBuf.hasRemaining() && counter < 3 ) {
            int bytesWritten = sc.write(outgoingBuf);
            if (bytesWritten == 0) {
                counter++;
            }
        }
        outgoingBuf.clear();
    }


    abstract String modifyString(String string);
}
