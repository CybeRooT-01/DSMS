package com.example.dsms.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Properties;
import com.example.dsms.repository.VenteRepositoryDakar;
import com.example.dsms.repository.VenteRepositoryThies;
import com.example.dsms.repository.VenteRepositoryStl;

@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.dsms.repository",
    includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = VenteRepositoryDakar.class),
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {VenteRepositoryThies.class, VenteRepositoryStl.class}),
    entityManagerFactoryRef = "dakarEntityManagerFactory",
    transactionManagerRef = "dakarTransactionManager"
)
public class DakarDataSourceConfig {


    @Primary
    @Bean(name = "dakarDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.dakar")
    public DataSource dakarDataSource() {
        return DataSourceBuilder.create().build();
    }


    @Primary
    @Bean(name = "dakarEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean dakarEntityManagerFactory(
            @Qualifier("dakarDataSource") DataSource dataSource) {
        
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.example.dsms.entity");
        
        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        
        Properties properties = new Properties();
        properties.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        properties.setProperty("hibernate.hbm2ddl.auto", "update");
        properties.setProperty("hibernate.show_sql", "false");
        properties.setProperty("hibernate.format_sql", "true");
        em.setJpaProperties(properties);
        
        return em;
    }


    @Primary
    @Bean(name = "dakarTransactionManager")
    public PlatformTransactionManager dakarTransactionManager(
            @Qualifier("dakarEntityManagerFactory") LocalContainerEntityManagerFactoryBean entityManagerFactory) {
        
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory.getObject());
        return transactionManager;
    }
}