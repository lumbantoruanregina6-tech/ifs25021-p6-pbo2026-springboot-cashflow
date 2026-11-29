package org.delcom.ifs25021springbootcashflow.config;

import org.delcom.ifs25021springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25021springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25021springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25021springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/** Composition root: seluruh wiring bean ada di sini. */
@Configuration
public class AppConfig {

    @Bean
    public SchemaInitializer schemaInitializer(DataSource dataSource) throws DomainException {
        SchemaInitializer schema = new SchemaInitializer(dataSource);
        schema.initialize();
        return schema;
    }

    @Bean
    public IUserRepository userRepository(DataSource dataSource, SchemaInitializer schema) {
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public ITransactionRepository transactionRepository(DataSource dataSource, SchemaInitializer schema) {
        return new JdbcTransactionRepository(dataSource);
    }

    @Bean
    public IFinanceAiService financeAiService(@Value("${OPENAI_ENDPOINT:}") String endpoint,
                                              @Value("${OPENAI_KEY:}") String key,
                                              @Value("${OPENAI_MODEL:}") String model) {
        return new OpenAiFinanceService(endpoint, key, model);
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir:uploads}") String uploadDir) throws DomainException {
        return new FileStorage(uploadDir);
    }

    @Bean
    public FinancePresenter financePresenter() {
        return new FinancePresenter();
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users,
                                   @Value("${app.root-username:admin}") String rootUsername,
                                   @Value("${app.root-password:admin}") String rootPassword) {
        return new AuthUseCase(users, rootUsername, rootPassword);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository users) {
        return new UserUseCase(users);
    }

    @Bean
    public FinanceUseCase financeUseCase(ITransactionRepository transactions) {
        return new FinanceUseCase(transactions);
    }

    @Bean
    public FinanceAiUseCase financeAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        return new FinanceAiUseCase(ai, finance);
    }

    /** Seed admin dari ROOT_USERNAME / ROOT_PASSWORD saat aplikasi start. */
    @Bean
    public ApplicationRunner rootAdminSeeder(AuthUseCase auth) {
        return args -> auth.ensureRootAdmin();
    }
}
