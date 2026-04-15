package jsw.config;

import com.zaxxer.hikari.HikariDataSource;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Value("${spring.ai.vectorstore.qdrant.host}")
    private String host;

    @Value("${spring.ai.vectorstore.qdrant.port}")
    private int port;

    @Value("${spring.ai.vectorstore.qdrant.use-tls:false}")
    private boolean useTls;

    @Value("${spring.ai.vectorstore.qdrant.api-key:}")
    private String apiKey;

    @Primary
    @Bean(name = "tmsDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.tms.hikari")
    public DataSource tmsDataSource() {
        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean
    public QdrantClient qdrantClient() {
        QdrantGrpcClient.Builder grpcClientBuilder =
                QdrantGrpcClient.newBuilder(host, port, useTls);

        // api-key가 설정된 경우에만 적용
        if (StringUtils.hasText(apiKey)) {
            grpcClientBuilder.withApiKey(apiKey);
        }

        return new QdrantClient(grpcClientBuilder.build());
    }
    /*@Bean(name = "vectorDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.vector.hikari")
    public DataSource vectorDataSource() {
        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .build();
    }*/
}
