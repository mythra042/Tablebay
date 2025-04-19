package fr.univartois.cril.tablebay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "fr.univartois.cril.tablebay.repository")
public class TablebayApplication {
    public static void main(String[] args) {
        SpringApplication.run(TablebayApplication.class, args);
    }
}
