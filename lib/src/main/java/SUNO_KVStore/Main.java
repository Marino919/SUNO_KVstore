package SUNO_KVStore;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class Main {
	public static void main(String[] args) {
		ServerSocketChannel listenerChannel = null;
		Selector selector;
		SelectionKey listenerKey;
		
		try {
			System.out.print("Getting selector...");
			selector = Selector.open();
			System.out.print("DONE\n");
		} catch (IOException e) {
			e.printStackTrace();
			throw new Error("Unable to get selector");
		}
	
		try {
			System.out.print("Getting listener... ");
		
			listenerChannel = ServerSocketChannel.open();
			listenerChannel.setOption(StandardSocketOptions.SO_REUSEADDR, true);
			listenerChannel.socket().bind(new InetSocketAddress("localhost", 4000));
			listenerChannel.configureBlocking(false);
			listenerKey = listenerChannel.register(selector, SelectionKey.OP_ACCEPT);
			
			System.out.print("DONE\n");
		} catch (IOException e) {
			e.printStackTrace();
			throw new Error("Unable to get listener channel");
		}
		
		
		System.out.println("SUNO layer running");
		
		while(true) {
			try {
				
				selector.select();

				Set<SelectionKey> activeClientKeys = selector.selectedKeys();
				System.out.println(activeClientKeys.size() + " keys active");
				
				for (SelectionKey currentKey : activeClientKeys) {
					
					if (currentKey == listenerKey && listenerKey.isAcceptable()) {
						
						SocketChannel clientChannel = listenerChannel.accept();
						if (clientChannel == null) continue;
						clientChannel.configureBlocking(false);
						SelectionKey clientKey = clientChannel.register(selector, SelectionKey.OP_READ);
						
						SocketChannel engineServerChannel = SocketChannel.open(); 
						engineServerChannel.setOption(StandardSocketOptions.SO_REUSEADDR, true);
						engineServerChannel.connect(new InetSocketAddress("localhost", 3999));
						engineServerChannel.configureBlocking(false);
						SelectionKey serverKey = engineServerChannel.register(selector, SelectionKey.OP_READ);
						
						BridgingKit clientKit = new BridgingKit(clientChannel, engineServerChannel);
						BridgingKit serverKit = new BridgingKit(engineServerChannel, clientChannel);
						clientKey.attach(clientKit);
						serverKey.attach(serverKit);
		 				
		 			
		 				System.out.println("New client connected");
					}
					if (currentKey.isReadable()) { 
						
						BridgingKit bKit = (BridgingKit)currentKey.attachment();
						
						bKit.bridge();
						
					}
				}
					
				
			} catch (Exception e) {
				e.printStackTrace();
			}
			
		}
		
	}
}
