package _SUNO_KVStore;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class Main {
	public static void main(String[] args) {
		ServerSocketChannel listenerChannel;
		Selector selector;		
	
		try {
			System.out.print("Getting listener...");
			listenerChannel = ServerSocketChannel.open();
			System.out.print("DONE");
		} catch (IOException e) {
			e.printStackTrace();
			throw new Error("Unable to get listener channel");
		}
		
		
		try {
			System.out.print("Getting selector...");
			selector = Selector.open();
			System.out.print("DONE");
		} catch (IOException e) {
			e.printStackTrace();
			throw new Error("Unable to get selector");
		}
		
		System.out.println("SUNO layer running");
		
		while(true) {
			try {
				SocketChannel clientChannel = listenerChannel.accept();
				SocketChannel engineServerChannel;
				
				clientChannel.configureBlocking(false);
				int incomingInterestSet = SelectionKey.OP_READ | SelectionKey.OP_WRITE;
				SelectionKey clientKey = clientChannel.register(selector, incomingInterestSet);
			
				engineServerChannel = SocketChannel.open();
				engineServerChannel.connect(new InetSocketAddress("localhost", 3999));
				MiddlemanCommunicationKit clientComKit = new MiddlemanCommunicationKit(clientChannel, engineServerChannel);
 				clientKey.attach(clientComKit);
				
 				
 				
				Set<SelectionKey> activeKeys = selector.selectedKeys();
				
				for (SelectionKey currentKey : activeKeys) {
					
					MiddlemanCommunicationKit comKit = (MiddlemanCommunicationKit)currentKey.attachment();
					
					if (currentKey.isReadable()) { 
						
						//Reading from the client
						String requestedCommand = comKit.loadCommand();
						//TODO: handle command:
						
						//TODO: send the command to the server through the outgoing server buffer:
						comKit.engineSend(requestedCommand);
					
					}
					if (currentKey.isReadable()) {
						//TODO: get responses from the server through the incoming sever buffer
						String response = comKit.loadResponse();
						//TODO: send responses to the client through outgoing client buffer
						comKit.clientSend(response);
					}
					
				}
				
			} catch (Exception e) {
				e.printStackTrace();
			}
			
		}
		
	}
}
