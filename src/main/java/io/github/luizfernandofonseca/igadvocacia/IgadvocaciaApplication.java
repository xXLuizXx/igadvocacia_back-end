package io.github.luizfernandofonseca.igadvocacia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class IgadvocaciaApplication {

	public static void main(String[] args) {
		SpringApplication.run(IgadvocaciaApplication.class, args);
	}

}
