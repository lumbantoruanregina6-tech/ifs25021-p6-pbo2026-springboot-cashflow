package org.delcom.ifs25021springbootcashflow.config;

import org.delcom.ifs25021springbootcashflow.TestDataSource;
import org.delcom.ifs25021springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25021springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25021springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25021springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.UserUseCase;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {
    @Test
    void wiringBeanLengkapDanSeedAdmin() throws Exception {
        AppConfig config = new AppConfig();
        DataSource ds = TestDataSource.h2();

        SchemaInitializer schema = config.schemaInitializer(ds);
        IUserRepository users = config.userRepository(ds, schema);
        ITransactionRepository txs = config.transactionRepository(ds, schema);
        assertTrue(users instanceof JdbcUserRepository);
        assertTrue(txs instanceof JdbcTransactionRepository);

        IFinanceAiService ai = config.financeAiService("http://x", "k", "m");
        assertTrue(ai instanceof OpenAiFinanceService);
        FileStorage storage = config.fileStorage(Files.createTempDirectory("cfg").toString());
        assertTrue(Files.isDirectory(storage.getUploadDir()));
        assertTrue(config.financePresenter() instanceof FinancePresenter);

        AuthUseCase auth = config.authUseCase(users, "root", "toor");
        UserUseCase userUc = config.userUseCase(users);
        FinanceUseCase finance = config.financeUseCase(txs);
        FinanceAiUseCase financeAi = config.financeAiUseCase(ai, finance);
        assertNotNull(financeAi);

        config.rootAdminSeeder(auth).run(null);
        config.rootAdminSeeder(auth).run(null); // seed ulang tidak menggandakan
        assertEquals(1, userUc.listUsers().size());
        assertTrue(auth.login("root", "toor").isAdmin());
    }
}
