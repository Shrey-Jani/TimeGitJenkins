package ca.sheridancollege.janishre;

import ca.sheridancollege.janishre.config.AsyncSyncConfiguration;
import ca.sheridancollege.janishre.config.EmbeddedSQL;
import ca.sheridancollege.janishre.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(classes = { Lec111JHipsterdirectoryApp.class, JacksonConfiguration.class, AsyncSyncConfiguration.class })
@EmbeddedSQL
public @interface IntegrationTest {
}
