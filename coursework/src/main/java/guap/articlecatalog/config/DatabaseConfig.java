package guap.articlecatalog.config;

import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import org.h2.tools.RunScript;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class DatabaseConfig {

    @Bean
    public DataSource dataSource() throws IOException, SQLException {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:~/article-catalog-data/catalog");
        source.setUser("sa");
        source.setPassword("");

        try (Connection connection = source.getConnection();
                InputStreamReader schema = new InputStreamReader(new ClassPathResource("schema.sql").getInputStream(),
                        StandardCharsets.UTF_8)) {
            RunScript.execute(connection, schema);
        }
        return source;
    }
}