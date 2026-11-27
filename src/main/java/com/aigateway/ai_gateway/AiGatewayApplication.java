package com.aigateway.ai_gateway;

import com.aigateway.ai_gateway.openai.OpenAiClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
@ConfigurationPropertiesScan
public class AiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiGatewayApplication.class, args);
	}

	@Bean
    CommandLineRunner test(OpenAiClient client) {
		return args -> System.out.println(client.generate("Say hello"));
	}

}
