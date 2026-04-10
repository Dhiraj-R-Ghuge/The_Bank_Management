package com.bank.the.bank;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
		info=@Info(
				title="The Java Bank",
				description = "Bakcend Rest API  for The JAVA BANK",
				version = "v1.0",
				contact=@Contact(
						name="Dhiraj Ghuge",
						email = "dhirajghuge24@gmail.com",
						url="https://github.com/Dhiraj-R-Ghuge/The_Bank_Management"
				),
				license = @License(
						name="The Java Bank",
						url="https://github.com/Dhiraj-R-Ghuge/The_Bank_Management"
				)
		),
				externalDocs=@ExternalDocumentation(
						description = "The Java  Bank App Documentation",
						url="https://github.com/Dhiraj-R-Ghuge/The_Bank_Management"


				)
		)
public class   Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
