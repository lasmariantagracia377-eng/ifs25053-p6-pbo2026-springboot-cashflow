package org.delcom.ifs25053springbootcashflow;

import org.delcom.ifs25053springbootcashflow.adapter.repository.SchemaInitializer;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import javax.sql.DataSource;
import java.util.UUID;

public final class TestDb {
    private TestDb() {}

    public static DataSource create() {
        DriverManagerDataSource ds = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(ds);
        return ds;
    }
}