package com.tiny.netmodel.matrixlink.gatewaynetty;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MatrixLinkGatewayNettyApplication {

    private static final Logger log = LoggerFactory.getLogger(MatrixLinkGatewayNettyApplication.class);
    private static final int PORT = 9090;

    public static void main(String[] args) {

        log.info("=========================================");
        log.info("Matrix Netty Gateway Starting...");
        log.info("Java Version: {}", System.getProperty("java.version"));
        log.info("Netty Version: {}", io.netty.util.Version.identify().get("netty-version"));
        log.info("=========================================");

        // 1. 创建 BossGroup和WorkerGroup (Reactor 主从多线程模型)
        // BossGroup 负责处理连接请求，WorkerGroup 负责处理 IO 读写
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        // 默认 cpu 核心数 * 2
        EventLoopGroup workerGroup = new NioEventLoopGroup();

        try {
            // 2. 配置服务端启动参数
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
                    // 使用 NIO 传输通道
                    .channel(NioServerSocketChannel.class)
                    // 全连接队列大小
                    .option(ChannelOption.SO_BACKLOG, 128)
                    // 保持连接
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch) {
                            // 暂时不添加任何 Handler, 只验证端口能否监听
                            log.info("New connection accepted from: {}", ch.remoteAddress());
                        }
                    });

            // 3. 绑定端口并同步等待成功
            ChannelFuture f = b.bind(PORT).sync();
            log.info("Matrix Netty Gateway started and listening on port {}", PORT);

            // 4. 等待服务器 socket 关闭
            f.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            // 5. 优雅停机，释放线程资源
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }

        SpringApplication.run(MatrixLinkGatewayNettyApplication.class, args);
    }

}
