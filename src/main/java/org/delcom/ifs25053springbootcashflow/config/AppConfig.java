package org.delcom.ifs25053springbootcashflow.config;

import org.delcom.ifs25053springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25053springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25053springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25053springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25053springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25053springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25053springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25053springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25053springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25053springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25053springbootcashflow.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import javax.sql.DataSource;

@Configuration(proxyBeanMethods = false)
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public ITransactionRepository transactionRepository(DataSource dataSource) {
        return new JdbcTransactionRepository(dataSource);
    }

    @Bean
    public IFinanceAiService financeAiService(@Value("${app.openai.endpoint}") String endpoint,
                                              @Value("${app.openai.key}") String key,
                                              @Value("${app.openai.model}") String model) {
        return new OpenAiFinanceService(endpoint, key, model);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users) { return new AuthUseCase(users); }

    @Bean
    public FinanceUseCase financeUseCase(ITransactionRepository transactions) {
        return new FinanceUseCase(transactions);
    }

    @Bean
    public FinanceAiUseCase financeAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        return new FinanceAiUseCase(ai, finance);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository users) { return new UserUseCase(users); }

    @Bean
    public FinancePresenter financePresenter() { return new FinancePresenter(); }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(AuthUseCase authUseCase,
                                           @Value("${app.root-username}") String rootUsername,
                                           @Value("${app.root-password}") String rootPassword) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Bean
    public WebMvcConfigurer uploadsConfigurer(FileStorage storage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**").addResourceLocations(storage.locationUri());
            }
        };
    }
}