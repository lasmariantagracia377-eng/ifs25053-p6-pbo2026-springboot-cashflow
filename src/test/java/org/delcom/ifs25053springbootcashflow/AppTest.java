package org.delcom.ifs25053springbootcashflow;

import com.vaadin.flow.server.AppShellSettings;
import org.delcom.ifs25053springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25053springbootcashflow.config.AppConfig;
import org.delcom.ifs25053springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25053springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25053springbootcashflow.usecase.FinanceUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.GenericWebApplicationContext;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {
    @TempDir Path tmp;

    @Test
    void dotEnv() throws Exception {
        Path env = tmp.resolve(".env");
        Files.writeString(env, String.join("\n",
                "# komentar", "", "NOEQUALS", "=novalue", "CF_A=1", "CF_Q=\"quoted\"", "CF_BAD=\"oops",
                "CF_ONE=\"", "CF_EMPTY=", "CF_PRE=baru", "PATH=zzz"));
        System.setProperty("CF_PRE", "lama");
        try {
            DotEnv.load(env);
            assertEquals("1", System.getProperty("CF_A"));
            assertEquals("quoted", System.getProperty("CF_Q"));
            assertEquals("\"oops", System.getProperty("CF_BAD"));
            assertEquals("\"", System.getProperty("CF_ONE"));
            assertEquals("", System.getProperty("CF_EMPTY"));
            assertEquals("lama", System.getProperty("CF_PRE"));
            assertNull(System.getProperty("PATH"));
            DotEnv.load(tmp.resolve("tidak-ada"));
            DotEnv.load();
        } finally {
            for (String k : new String[]{"CF_A", "CF_Q", "CF_BAD", "CF_ONE", "CF_EMPTY", "CF_PRE"}) {
                System.clearProperty(k);
            }
        }
    }

    @Test
    void appConfigWiring() throws Exception {
        DataSource ds = TestDb.create();
        AppConfig c = new AppConfig();
        IUserRepository users = c.userRepository(ds);
        ITransactionRepository txs = c.transactionRepository(ds);
        IFinanceAiService ai = c.financeAiService("http://localhost", "k", "m");
        AuthUseCase auth = c.authUseCase(users);
        FinanceUseCase finance = c.financeUseCase(txs);
        assertNotNull(c.financeAiUseCase(ai, finance));
        assertNotNull(c.userUseCase(users));
        assertNotNull(c.financePresenter());
        FileStorage storage = c.fileStorage(tmp.resolve("uploads").toString());

        c.seedRootAdmin(auth, "root", "rootpw").run(null);
        assertTrue(users.findByUsername("root").orElseThrow().isAdmin());

        WebMvcConfigurer web = c.uploadsConfigurer(storage);
        ResourceHandlerRegistry registry =
                new ResourceHandlerRegistry(new GenericWebApplicationContext(), new MockServletContext());
        web.addResourceHandlers(registry);
        assertTrue(registry.hasMappingForPattern("/uploads/**"));
    }

    @Test
    void mainRunsSpringApplication() throws Exception {
        String[] args = {"--test"};
        try (MockedStatic<SpringApplication> spring = Mockito.mockStatic(SpringApplication.class)) {
            App.main(args);
            spring.verify(() -> SpringApplication.run(App.class, args));
        }
    }

    @Test
    void configurePageSetsTitleAndMeta() {
        AppShellSettings settings = Mockito.mock(AppShellSettings.class);
        new App().configurePage(settings);
        Mockito.verify(settings).setPageTitle("Cashflow");
        Mockito.verify(settings).addMetaTag(Mockito.eq("description"), Mockito.anyString());
    }
}