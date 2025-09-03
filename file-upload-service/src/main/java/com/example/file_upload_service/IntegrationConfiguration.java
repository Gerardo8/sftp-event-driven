package com.example.file_upload_service;

import org.apache.commons.net.ftp.FTPFile;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.expression.common.LiteralExpression;
import org.springframework.integration.file.remote.RemoteFileTemplate;
import org.springframework.integration.file.remote.session.SessionFactory;
import org.springframework.integration.ftp.session.DefaultFtpSessionFactory;
import org.springframework.integration.ftp.session.FtpRemoteFileTemplate;

import static org.apache.commons.net.ftp.FTPClient.PASSIVE_LOCAL_DATA_CONNECTION_MODE;

@Configuration
public class IntegrationConfiguration {


    @Bean
    public SessionFactory<FTPFile> sessionFactory() {

        final DefaultFtpSessionFactory sessionFactory = new DefaultFtpSessionFactory();

        sessionFactory.setUsername("gerardo");
        sessionFactory.setPassword("pw");
        sessionFactory.setHost("localhost");
        sessionFactory.setPort(7777);
        sessionFactory.setClientMode(PASSIVE_LOCAL_DATA_CONNECTION_MODE);

        return sessionFactory;
    }

    @Bean
    public RemoteFileTemplate<FTPFile> remoteFileTemplate() {

        final RemoteFileTemplate<FTPFile> remoteFileTemplate = new FtpRemoteFileTemplate(this.sessionFactory());
        remoteFileTemplate.setRemoteDirectoryExpression(new LiteralExpression("/"));
        remoteFileTemplate.setUseTemporaryFileName(false);

        return remoteFileTemplate;
    }
}
