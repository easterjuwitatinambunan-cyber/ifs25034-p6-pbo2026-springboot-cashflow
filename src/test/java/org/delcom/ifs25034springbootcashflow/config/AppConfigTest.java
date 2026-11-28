package org.delcom.ifs25034springbootcashflow.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25034springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.UserUseCase;
import java.nio.file.Path;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

/** AppTest: merakit seluruh bean lewat composition root (H2) lalu menjalankan satu alur penuh. */
class AppConfigTest {

    @TempDir
    Path tmp;

    @Test
    void wiresBeansAndRunsEndToEndFlow() throws Exception {
        AppConfig config = new AppConfig(tmp.toString());
        DataSource ds = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");

        IUserRepository users = config.userRepository(ds);
        ITransactionRepository transactions = config.transactionRepository(ds, users);
        IFinanceAiService ai = config.financeAiService("", "", "");
        AuthUseCase auth = config.authUseCase(users);
        FinanceUseCase finance = config.financeUseCase(transactions);
        FinanceAiUseCase financeAi = config.financeAiUseCase(ai, finance);
        UserUseCase userUseCase = config.userUseCase(users);
        assertNotNull(config.financePresenter());
        assertSame(config.fileStorage(), config.fileStorage());

        config.seedRootAdmin(auth, "admin", "admin").run(null);
        config.seedRootAdmin(auth, "admin", "admin").run(null);
        assertEquals(1, userUseCase.listUsers().size());
        assertEquals(Role.ADMIN, auth.login("admin", "admin").getRole());

        User user = auth.register("easter", "rahasia1", "Easter");
        finance.addTransaction(user.getId(), "Gaji", "5000000", TransactionType.INCOME, null);
        finance.addTransaction(user.getId(), "Makan", "25000", TransactionType.EXPENSE, null);
        assertEquals(4975000, finance.getBalance(user.getId()));
        assertThrows(Exception.class, () -> financeAi.generateTransactions("apa saja"));
    }

    @Test
    void mapsUploadsFolder() {
        AppConfig config = new AppConfig(tmp.toString());
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class, RETURNS_DEEP_STUBS);
        config.addResourceHandlers(registry);
        String expected = config.fileStorage().getRoot().toUri().toString().replaceAll("/+$", "") + "/";
        verify(registry.addResourceHandler("/uploads/**")).addResourceLocations(expected);
    }
}
