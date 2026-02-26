package com.example.backend.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public OpenAPI defineOpenApi() {
        Server devServer = new Server();
        devServer.setUrl("http:
        devServer.setDescription("Servidor de Desenvolvimento");
        Server dockerServer = new Server();
        dockerServer.setUrl("http:
        dockerServer.setDescription("Servidor Docker");
        Server prodServer = new Server();
        prodServer.setUrl("https:
        prodServer.setDescription("Servidor de Produção");
        Contact contact = new Contact();
        contact.setName("Equipe BIP");
        contact.setEmail("suporte@exemplo.com");
        License license = new License()
                .name("Apache 2.0")
                .url("https:
        Info info = new Info()
                .title("API de Gerenciamento de Benefícios")
                .version("1.0.0")
                .description("API REST para gerenciar benefícios com validações robustas e transferências seguras. " +
                             "Este sistema implementa arquitetura em camadas (Spring Boot + EJB + PostgreSQL) " +
                             "com correção de bugs críticos de saldo negativo e lost updates através de locks pessimistas.")
                .contact(contact)
                .license(license);
        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, dockerServer, prodServer));
    }
}
