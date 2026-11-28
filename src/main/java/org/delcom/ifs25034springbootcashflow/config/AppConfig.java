package org.delcom.ifs25034springbootcashflow.config;

import org.delcom.ifs25034springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25034springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25034springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25034springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25034springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25034springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25034springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25034springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.UserUseCase;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Composition root: seluruh wiring bean ada di sini (bukan new tersebar di view). */
@Configuration
public class AppConfig implements WebMvcConfigurer {

    private final FileStorage fileStorage;

    public AppConfig(@Value("${app.upload-dir}") String uploadDir) {
        this.fileStorage = new FileStorage(uploadDir);
    }

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public ITransactionRepository transactionRepository(DataSource dataSource, IUserRepository userRepository) {
        // parameter userRepository memastikan tabel (SchemaInitializer) sudah dibuat lebih dulu
        return new JdbcTransactionRepository(dataSource);
    }

    @Bean
    public IFinanceAiService financeAiService(@Value("${app.openai.endpoint:}") String endpoint,
                                              @Value("${app.openai.key:}") String key,
                                              @Value("${app.openai.model:}") String model) {
        return new OpenAiFinanceService(endpoint, key, model);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public FinanceUseCase financeUseCase(ITransactionRepository transactionRepository) {
        return new FinanceUseCase(transactionRepository);
    }

    @Bean
    public FinanceAiUseCase financeAiUseCase(IFinanceAiService financeAiService, FinanceUseCase financeUseCase) {
        return new FinanceAiUseCase(financeAiService, financeUseCase);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository) {
        return new UserUseCase(userRepository);
    }

    @Bean
    public FinancePresenter financePresenter() {
        return new FinancePresenter();
    }

    @Bean
    public FileStorage fileStorage() {
        return fileStorage;
    }

    @Bean
    public ApplicationRunner seedRootAdmin(AuthUseCase authUseCase,
                                           @Value("${app.root-username}") String rootUsername,
                                           @Value("${app.root-password}") String rootPassword) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = fileStorage.getRoot().toUri().toString().replaceAll("/+$", "") + "/";
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}
