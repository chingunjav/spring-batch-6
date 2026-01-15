package com.chiba.SpringBatch6;

import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JobRepositoryFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchRepositoryConfig {
    @Bean
    @SuppressWarnings("removal")
    @Primary
    public JobRepository mysqlJobRepository(DataSource dataSource,
                                       PlatformTransactionManager transactionManager) throws Exception {
        JobRepositoryFactoryBean factory = new JobRepositoryFactoryBean();
        factory.setDataSource(dataSource);              // Connect to MySQL
        factory.setTransactionManager(transactionManager); // Use transaction manager
        factory.setDatabaseType("mysql");               // Tell Spring Batch it's MySQL
        factory.afterPropertiesSet();
        return factory.getObject();
    }
}
