package az.examapp.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Active only under the "migrate" profile (one-shot DB migration runs, used as a
 * pre-deploy gate: CI runs the image with this profile first — if Liquibase +
 * Hibernate validation succeed, this runner exits 0 and the real deploy proceeds;
 * if migration fails, context startup throws before this runs and the JVM exits
 * non-zero, aborting the deploy before it touches the running backend.
 */
@Slf4j
@Component
@Profile("migrate")
@RequiredArgsConstructor
public class MigrationExitRunner implements ApplicationRunner {

    private final ConfigurableApplicationContext context;

    @Override
    public void run(ApplicationArguments args) {
        log.info("Migration profile: Liquibase + schema validation succeeded — exiting 0");
        int exitCode = SpringApplication.exit(context, () -> 0);
        System.exit(exitCode);
    }
}
