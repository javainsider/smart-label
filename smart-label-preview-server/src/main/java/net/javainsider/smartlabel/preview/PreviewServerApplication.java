// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.preview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Run with: {@code mvn -pl smart-label-preview-server -am spring-boot:run} (port 8080). */
@SpringBootApplication
public class PreviewServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PreviewServerApplication.class, args);
    }
}
