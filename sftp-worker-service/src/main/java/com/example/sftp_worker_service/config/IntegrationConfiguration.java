package com.example.sftp_worker_service.config;

import org.apache.commons.net.ftp.FTPFile;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.file.remote.RemoteFileTemplate;
import org.springframework.integration.file.remote.session.SessionFactory;
import org.springframework.integration.ftp.session.DefaultFtpSessionFactory;
import org.springframework.integration.ftp.session.FtpRemoteFileTemplate;

@Configuration
public class IntegrationConfiguration {

    @Bean
    public SessionFactory<FTPFile> sessionFactory() {

        final DefaultFtpSessionFactory sessionFactory = new DefaultFtpSessionFactory();

        sessionFactory.setUsername("gerardo");
        sessionFactory.setPassword("pw");
        sessionFactory.setHost("localhost");
        sessionFactory.setPort(7777);

        return sessionFactory;
    }

    @Bean
    public RemoteFileTemplate<FTPFile> remoteFileTemplate() {

        return new FtpRemoteFileTemplate(this.sessionFactory());
    }
}
