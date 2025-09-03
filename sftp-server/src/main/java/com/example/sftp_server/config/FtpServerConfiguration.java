package com.example.sftp_server.config;

import com.example.sftp_server.repository.UserEntityRepository;
import com.example.sftp_server.security.FtpUserManager;
import org.apache.ftpserver.ConnectionConfig;
import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.filesystem.nativefs.NativeFileSystemFactory;
import org.apache.ftpserver.ftplet.FileSystemFactory;
import org.apache.ftpserver.ftplet.Ftplet;
import org.apache.ftpserver.ftplet.UserManager;
import org.apache.ftpserver.impl.DefaultConnectionConfig;
import org.apache.ftpserver.listener.Listener;
import org.apache.ftpserver.listener.ListenerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.ftp.server.ApacheMinaFtplet;
import org.springframework.util.Assert;

import java.io.File;
import java.util.Collections;
import java.util.Map;

@Configuration
public class FtpServerConfiguration {

    @Bean
    public Ftplet apacheMinaFtplet() {

        return new ApacheMinaFtplet();
    }

    @Bean
    public FileSystemFactory fileSystemFactory() {
        NativeFileSystemFactory fileSystemFactory = new NativeFileSystemFactory();
        fileSystemFactory.setCreateHome(true);
        fileSystemFactory.setCaseInsensitive(false);
        return fileSystemFactory::createFileSystemView;
    }

    @Bean
    public Listener nioListener(@Value("${ftp.port:7777}") int port) {
        ListenerFactory listenerFactory = new ListenerFactory();
        listenerFactory.setPort(port);
        return listenerFactory.createListener();
    }

    @Bean
    public FtpServer ftpServer(Map<String, Ftplet> ftpletMap, UserManager userManager, Listener nioListener, FileSystemFactory fileSystemFactory) {
        final var ftpServerFactory = new FtpServerFactory();

        ftpServerFactory.setListeners(Collections.singletonMap("nioListener", nioListener));
        ftpServerFactory.setFileSystem(fileSystemFactory);
        ftpServerFactory.setFtplets(ftpletMap);
        ftpServerFactory.setUserManager(userManager);

        return ftpServerFactory.createServer();
    }

    @Bean
    public DisposableBean destroysFtpServer(FtpServer ftpServer) {
        return ftpServer::stop;
    }

    @Bean
    public InitializingBean startsFtpServer(FtpServer ftpServer) {
        return ftpServer::start;
    }

    @Bean
    public UserManager userManager(@Value("${ftp.root:/tmp/nas}") File root, UserEntityRepository userEntityRepository) {
        Assert.isTrue(root.exists() || root.mkdirs(), "the root directory must exist.");
        return new FtpUserManager(root, userEntityRepository);
    }
}