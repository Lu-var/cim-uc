package cl.duocuc.cimuc.backend;

import cl.duocuc.cimuc.backend.catalog.ProjectEntity;
import cl.duocuc.cimuc.backend.catalog.ProjectRepository;
import cl.duocuc.cimuc.backend.account.AccountEntity;
import cl.duocuc.cimuc.backend.account.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@SpringBootApplication
public class CimBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(CimBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner seedProjects(ProjectRepository projects) {
        return args -> {
            if (projects.count() > 0) return;
            projects.saveAll(List.of(
                    project(1, "Edificio Experimental de 6 Pisos en CLT", "Diseño estructural y monitoreo de una torre de madera contralaminada.", 2025, "En curso", 1, "Construcción en Madera"),
                    project(2, "Vivienda Social Modular de Alta Eficiencia", "Prototipo habitacional industrializado con envolvente térmica optimizada.", 2025, "En curso", 1, "Construcción en Madera"),
                    project(3, "Monitoreo Sísmico de Estructuras Masivas", "Sensores para detectar desplazamientos en estructuras de madera.", 2024, "Finalizado", 3, "Estructuras y Sismicidad"),
                    project(4, "Adhesivos Base Lignina", "Resinas biobasadas para tableros OSB y vigas laminadas.", 2024, "En curso", 2, "Biotecnología y Materiales"),
                    project(5, "ACV Madera versus Hormigón", "Estudio de carbono incorporado y ciclo de vida de edificios.", 2024, "Finalizado", 4, "Sostenibilidad y Ciclo de Vida"),
                    project(6, "Conexiones Dúctiles con Pasadores de Acero", "Ensayos cíclicos de conexiones para estructuras de madera.", 2023, "Finalizado", 3, "Estructuras y Sismicidad"),
                    project(7, "Tratamiento Térmico para Especies Nativas", "Mejora de durabilidad y estabilidad dimensional de maderas chilenas.", 2023, "Finalizado", 2, "Biotecnología y Materiales"),
                    project(8, "Pabellón de Ensaye Acústico", "Evaluación del aislamiento acústico en entrepisos.", 2023, "Finalizado", 1, "Construcción en Madera"),
                    project(9, "Calculadora de Huella de Carbono", "Estimación de emisiones en proyectos de edificación.", 2025, "En curso", 4, "Sostenibilidad y Ciclo de Vida"),
                    project(10, "Refuerzo Sismo-Resistente de Adobe", "Alternativas de refuerzo para construcciones patrimoniales.", 2022, "Finalizado", 3, "Estructuras y Sismicidad"),
                    project(11, "Nanocelulosa para Embalaje Inteligente", "Films biodegradables para aplicaciones de embalaje.", 2025, "En curso", 2, "Biotecnología y Materiales")
            ));
        };
    }

    @Bean
    @Profile("demo")
    CommandLineRunner seedDemoAccount(AccountRepository accounts, PasswordEncoder passwordEncoder) {
        return args -> {
            String email = "demo@example.test";
            if (accounts.existsByEmail(email)) return;
            accounts.save(new AccountEntity(
                    "Usuario Demo", email, passwordEncoder.encode("ClaveDemo123")));
        };
    }

    private static ProjectEntity project(
            long id, String title, String description, int year, String status, int areaId, String areaName
    ) {
        return new ProjectEntity(id, title, description, year, status, areaId, areaName);
    }
}
