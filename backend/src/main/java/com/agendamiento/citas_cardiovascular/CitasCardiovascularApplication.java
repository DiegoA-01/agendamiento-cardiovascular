package com.agendamiento.citas_cardiovascular;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API de citas.
 *
 * <p>Es un monolito modular: un solo programa con un módulo por tabla ({@code medico}, {@code horario} y
 * {@code cita}). Las peticiones siguen siempre el mismo camino:
 * {@code controller -> service -> repository -> PostgreSQL}.
 */
@SpringBootApplication
public class CitasCardiovascularApplication {

	public static void main(String[] args) {
		SpringApplication.run(CitasCardiovascularApplication.class, args);
	}

}
