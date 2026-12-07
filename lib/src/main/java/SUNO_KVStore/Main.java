package SUNO_KVStore;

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
		SocketChannel engineServerChannel;
	
		try {
			System.out.print("Getting listener...");
			listenerChannel = ServerSocketChannel.open();
			listenerChannel.socket().bind(new InetSocketAddress("localhost", 4000));
			System.out.print("DONE\n");
		} catch (IOException e) {
			e.printStackTrace();
			throw new Error("Unable to get listener channel");
		}
		
		
		try {
			System.out.print("Getting selector...");
			selector = Selector.open();
			System.out.print("DONE\n");
		} catch (IOException e) {
			e.printStackTrace();
			throw new Error("Unable to get selector");
		}
		
		try {
			engineServerChannel = SocketChannel.open();
			engineServerChannel.connect(new InetSocketAddress("localhost", 3999));
		} catch(IOException e) {
			throw new Error("ENGINE NOT RUNNING");
		}
		
		System.out.println("SUNO layer running");
		
		while(true) {
			try {
				SocketChannel clientChannel = listenerChannel.accept();
				
				
				clientChannel.configureBlocking(false);
				int incomingInterestSet = SelectionKey.OP_READ | SelectionKey.OP_WRITE;
				SelectionKey clientKey = clientChannel.register(selector, incomingInterestSet);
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
						//comKit.engineSend(requestedCommand);
						comKit.engineSend("OPEN marino");
					}
					
					if (currentKey.isReadable()) {
						//TODO: get responses from the server through the incoming sever buffer
						String response = comKit.loadResponse();
						//TODO: send responses to the client through outgoing client buffer
						System.out.println(response);
						comKit.clientSend(response);
					}
					
				}
				
			} catch (Exception e) {
				e.printStackTrace();
			}
			
		}
		
	}
}
