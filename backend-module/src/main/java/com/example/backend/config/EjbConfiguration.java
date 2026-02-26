package com.example.backend.config;
import com.example.ejb.BeneficioEjbServiceRemote;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Properties;

@Slf4j
@Configuration
public class EjbConfiguration {
    @Value("${ejb.server.host:ejb-server}")
    private String ejbServerHost;
    @Value("${ejb.server.port:4447}")
    private String ejbServerPort;
    @Bean(name = "remoteEjbContext")
    public InitialContext remoteEjbContext() throws NamingException {
        log.info("=== Inicializando Conexão EJB Remota (WildFly) ===");
        log.info("EJB Server: {}:{}", ejbServerHost, ejbServerPort);
        Properties properties = new Properties();
        properties.setProperty(Context.INITIAL_CONTEXT_FACTORY, 
            "org.wildfly.naming.client.WildFlyInitialContextFactory");
        properties.setProperty(Context.PROVIDER_URL, 
            String.format("remote+http:
        properties.setProperty(Context.SECURITY_PRINCIPAL, "admin");
        properties.setProperty(Context.SECURITY_CREDENTIALS, "admin123");
        properties.setProperty("jboss.naming.client.ejb.context", "true");
        InitialContext context = new InitialContext(properties);
        try {
            log.info("=== Tentando listar EJBs Remotos Disponíveis ===");
            javax.naming.NamingEnumeration<javax.naming.NameClassPair> list = context.list("");
            int count = 0;
            while (list.hasMore()) {
                javax.naming.NameClassPair pair = list.next();
                log.info("  - {} ({})", pair.getName(), pair.getClassName());
                count++;
            }
            log.info("Total: {} EJBs remotos", count);
        } catch (Exception e) {
            log.warn("Não foi possível listar JNDI remoto: {}", e.getMessage());
        }
        log.info("=== Conexão EJB Remota Estabelecida ===");
        return context;
    }
    @Bean
    @DependsOn("remoteEjbContext")
    public BeneficioEjbServiceRemote beneficioEjbService(InitialContext remoteEjbContext) throws NamingException {
        log.info("Lookup do EJB remoto BeneficioEjbService...");
        String[] possibleNames = {
            "ejb:/ejb-module-client/BeneficioEjbService!com.example.ejb.BeneficioEjbServiceRemote",
            "java:jboss/exported/ejb-module-client/BeneficioEjbService!com.example.ejb.BeneficioEjbServiceRemote",
            "java:global/ejb-module-client/BeneficioEjbService!com.example.ejb.BeneficioEjbServiceRemote",
            "ejb:/ejb-module/BeneficioEjbService!com.example.ejb.BeneficioEjbServiceRemote",
            "java:jboss/exported/ejb-module/BeneficioEjbService!com.example.ejb.BeneficioEjbServiceRemote"
        };
        for (String jndiName : possibleNames) {
            try {
                log.info("Tentando lookup remoto: {}", jndiName);
                BeneficioEjbServiceRemote ejb = (BeneficioEjbServiceRemote) remoteEjbContext.lookup(jndiName);
                log.info("✓ EJB remoto encontrado: {}", jndiName);
                return ejb;
            } catch (NamingException e) {
                log.debug("Falhou: {} - {}", jndiName, e.getMessage());
            }
        }
        throw new NamingException(
            String.format("EJB BeneficioEjbService não encontrado no servidor remoto %s:%s. " +
                         "Verifique se o servidor WildFly está rodando e o EJB foi deployado corretamente.",
                         ejbServerHost, ejbServerPort)
        );
    }
}
