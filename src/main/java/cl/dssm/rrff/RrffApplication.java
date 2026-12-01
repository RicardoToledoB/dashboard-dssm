package cl.dssm.rrff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Servidor unico institucional: RRFF-SSM (incluye PAC CGI-SSM). */
@SpringBootApplication(scanBasePackages={"cl.dssm.rrff", "cl.dssm.cgi.pac"})
@EntityScan(basePackages={"cl.dssm.rrff.domain", "cl.dssm.cgi.pac.model"})
@EnableJpaRepositories(basePackages={"cl.dssm.rrff.repository", "cl.dssm.cgi.pac.repository"})
public class RrffApplication {
    public static void main(String[] args) { SpringApplication.run(RrffApplication.class,args); }
}
