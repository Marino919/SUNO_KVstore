package suno_kvstore;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.StandardSocketOptions;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class Main {
	public static void main(String[] args) {
		Selector selector;

		ServerSocketChannel listenerChannel = null;
		SocketChannel userPasswordChannel = null;
		SocketChannel userLoggedInChannel = null;

		SelectionKey listenerKey;
		SelectionKey userDataKey;
		SelectionKey userLoggedInKey;
		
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

		try {
			System.out.print("Getting server channel... ");
			userPasswordChannel = SocketChannel.open();
			userPasswordChannel.setOption(StandardSocketOptions.SO_REUSEADDR, true);
			userPasswordChannel.connect(new InetSocketAddress("localhost", 3999));
			userPasswordChannel.configureBlocking(false);

			UserPasswordKit upkit = new UserPasswordKit(userPasswordChannel);
			upkit.open();
			System.out.print("DONE\n");
		} catch(IOException e) {
			e.printStackTrace();
			throw new Error("Unable to connect to user-password database");
		}

		try {
			System.out.print("Getting server channel... ");
			userLoggedInChannel = SocketChannel.open();
			userLoggedInChannel.setOption(StandardSocketOptions.SO_REUSEADDR, true);
			userLoggedInChannel.connect(new InetSocketAddress("localhost", 3999));
			userLoggedInChannel.configureBlocking(false);

			UserLoginKit ulkit = new UserLoginKit(userLoggedInChannel);
			ulkit.open();
			System.out.print("DONE\n");
		} catch(IOException e) {
			e.printStackTrace();
			throw new Error("Unable to connect to user-password database");
		}
		
		System.out.println("SUNO layer running");
		
		while(true) {
			
			try {
				selector.select();
			} catch(IOException e) {
				throw new Error("selector not working");
			}
			

			Set<SelectionKey> activeClientKeysSet = selector.selectedKeys();
			//System.out.println(activeClientKeysSet.size() + " keys active");
			Iterator<SelectionKey> activeKeysIt = activeClientKeysSet.iterator();
			while (activeKeysIt.hasNext()) {

				SelectionKey currentKey = activeKeysIt.next();
				activeKeysIt.remove();
				if (currentKey == listenerKey && listenerKey.isAcceptable()) {
					SocketChannel clientChannel = null;
					SocketChannel engineServerChannel = null;
					try {
						clientChannel = listenerChannel.accept();
						if (clientChannel == null) continue;
						clientChannel.configureBlocking(false);
						SelectionKey clientKey = clientChannel.register(selector, SelectionKey.OP_READ);

						engineServerChannel = SocketChannel.open();
						engineServerChannel.setOption(StandardSocketOptions.SO_REUSEADDR, true);
						engineServerChannel.connect(new InetSocketAddress("localhost", 3999));
						engineServerChannel.configureBlocking(false);
						SelectionKey serverKey = engineServerChannel.register(selector, SelectionKey.OP_READ);

						//client uses UserBridgingKit
						UserOrientedBridgingKit clientKit = new UserOrientedBridgingKit(clientChannel, engineServerChannel, userPasswordChannel, userLoggedInChannel);
						//server uses BridgingKit
						BridgingKit serverKit = new BridgingKit(engineServerChannel, clientChannel);
						clientKey.attach(clientKit);
						serverKey.attach(serverKit);


						System.out.println("New client connected");

					} catch (IOException e) {
						System.err.println("Client add failed: " + e);
						try { if (clientChannel != null) clientChannel.close();
						} catch (IOException eIgnore) {
							System.err.println("IGNORABLE: Client channel close failure");
						}
						try {
							if (engineServerChannel != null) engineServerChannel.close();
						} catch (IOException eIgnore) {
							System.err.println("IGNORABLE: Engine server channel close failure");
						}
					}
				}

				if (currentKey.isReadable()) {
					Object attachment = currentKey.attachment();
					UserOrientedBridgingKit ubkit = null;
					BridgingKit bkit = null;
					if (attachment instanceof UserOrientedBridgingKit) {
						ubkit = (UserOrientedBridgingKit) attachment;
					} else {
						bkit = (BridgingKit) attachment;
					}
					try {
						if (ubkit == null) {
							bkit.bridge();
						} else {
							ubkit.bridge();
						}

					} catch (IOException e) {
						System.out.println("Channel corrupt: " + e);
						try {
							if (bkit!=null && bkit.getPrimaryChannel() != null) bkit.getPrimaryChannel().close();
							if (ubkit!=null && ubkit.getPrimaryChannel() != null) ubkit.getPrimaryChannel().close();
						} catch (Exception eIgnore) {
							System.err.println("IGNORABLE: Primary channel close failure");
						}
						try {
							if (bkit!=null && bkit.getSecondaryChannel() != null) bkit.getSecondaryChannel().close();
							if (ubkit!=null && ubkit.getSecondaryChannel() != null) ubkit.getSecondaryChannel().close();
						} catch (Exception eIgnore) {
							System.err.println("IGNORABLE: Secondary channel close failure");
						}
					}
				}
			}
		}
	}
}
