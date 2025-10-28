package com.example.dsms.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Properties;
import com.example.dsms.repository.VenteRepositoryThies;
import com.example.dsms.repository.VenteRepositoryDakar;
import com.example.dsms.repository.VenteRepositoryStl;

/**
 * Configuration class for Thiès regional database.
 */
@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.dsms.repository",
    includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = VenteRepositoryThies.class),
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {VenteRepositoryDakar.class, VenteRepositoryStl.class}),
    entityManagerFactoryRef = "thiesEntityManagerFactory",
    transactionManagerRef = "thiesTransactionManager"
)
public class ThiesDataSourceConfig {


    @Bean(name = "thiesDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.thies")
    public DataSource thiesDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "thiesEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean thiesEntityManagerFactory(
            @Qualifier("thiesDataSource") DataSource dataSource) {
        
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


    @Bean(name = "thiesTransactionManager")
    public PlatformTransactionManager thiesTransactionManager(
            @Qualifier("thiesEntityManagerFactory") LocalContainerEntityManagerFactoryBean entityManagerFactory) {
        
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory.getObject());
        return transactionManager;
    }
}