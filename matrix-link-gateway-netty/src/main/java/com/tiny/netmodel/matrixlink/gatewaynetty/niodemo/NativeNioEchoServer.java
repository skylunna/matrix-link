package com.tiny.netmodel.matrixlink.gatewaynetty.niodemo;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

/**
 * Copyright (c) 2026 skyluna. All Rights Reserved.
 *
 * @Author: skylunna
 * @Date: 2026/7/3 11:02
 * @Description: NativeNioEchoServer 类功能描述
 *
 *      纯手工原生 Java NIO Echo Server
 *      目的：深刻理解 Selector、Channel、Buffer 的协作机制
 */
public class NativeNioEchoServer {

    public static void main(String[] args) throws IOException {
        // 1. 创建 Selector (多路复用器)，底层对应 Linux 的 epoll
        Selector selector = Selector.open();

        // 2. 创建 ServerSocketChannel (服务端通道)
        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        // 【关键】必须设置为非阻塞模式，否则 accept() 会阻塞，无法使用 Selector
        serverChannel.configureBlocking(false);
        serverChannel.bind(new InetSocketAddress(8888));

        // 3. 将 ServerChannel 注册到 Selector 上，监听“接入(ACCEPT)”事件
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("原生 NIO Echo Server 启动，监听端口: 8888");

        // 4. 核心事件循环 (Reactor 模型的雏形)
        while (true) {
            // 【关键】select() 会阻塞，直到有注册的事件发生。
            // 如果有事件，返回就绪的 Key 的数量。
            // 注意：这里虽然叫“阻塞”，但它是“阻塞在事件轮询上”，而不是阻塞在某个具体的 I/O 读写上。
            int readyChannels = selector.select();

            if (readyChannels == 0) {
                continue; // 没有事件，继续轮询
            }

            // 5. 获取发生事件的 SelectionKey 集合
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            Iterator<SelectionKey> keyIterator = selectedKeys.iterator();

            // 6. 遍历处理每个事件
            while (keyIterator.hasNext()) {
                SelectionKey key = keyIterator.next();

                if (key.isAcceptable()) {
                    // 处理新连接接入事件
                    handleAccept(key, selector);
                } else if (key.isReadable()) {
                    // 处理数据可读事件
                    handleRead(key);
                }

                // 【关键坑点】处理完后必须移除 Key，否则下次循环会重复处理！
                keyIterator.remove();
            }
        }
    }

    private static void handleAccept(SelectionKey key, Selector selector) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        // 接受新连接
        SocketChannel clientChannel = serverChannel.accept();
        // 【关键】客户端通道也必须设置为非阻塞
        clientChannel.configureBlocking(false);
        // 将客户端通道注册到 Selector，监听“可读(READ)”事件
        clientChannel.register(selector, SelectionKey.OP_READ);
        System.out.println("新连接接入: " + clientChannel.getRemoteAddress());
    }

    private static void handleRead(SelectionKey key) throws IOException {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(1024);

        // 读取数据到 Buffer
        int bytesRead = clientChannel.read(buffer);

        if (bytesRead > 0) {
            buffer.flip(); // 切换为读模式
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);
            String msg = new String(bytes);
            System.out.println("收到消息: " + msg);

            // Echo: 将消息原样发回
            ByteBuffer writeBuffer = ByteBuffer.wrap(("Echo: " + msg).getBytes());
            clientChannel.write(writeBuffer);
        } else if (bytesRead == -1) {
            // 客户端主动断开连接
            System.out.println("客户端断开连接");
            clientChannel.close();
        }
    }
}