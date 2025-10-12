package com.markgravestock.bookmark;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Repository;
import org.jmolecules.ddd.annotation.ValueObject;
import org.jmolecules.architecture.onion.classical.ApplicationServiceRing;
import org.reflections.Reflections;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

/**
 * Generates PlantUML C4 diagrams dynamically from jMolecules annotations
 */
public class DiagramGenerator {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: DiagramGenerator <output-directory>");
            System.exit(1);
        }

        var outputDir = Paths.get(args[0]);
        var generator = new DiagramGenerator();

        try {
            generator.generateDiagrams(outputDir);
            System.out.println("Successfully generated architecture diagrams");
        } catch (Exception e) {
            System.err.println("Failed to generate diagrams: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    public void generateDiagrams(Path outputDir) throws IOException {
        var reflections = new Reflections("com.markgravestock.bookmark");

        generateDomainModelDiagram(reflections, outputDir);
        generateOnionArchitectureDiagram(reflections, outputDir);
        generateC4ContextDiagram(outputDir);
        generateC4ContainerDiagram(outputDir);
    }

    private void generateDomainModelDiagram(Reflections reflections, Path outputDir) throws IOException {
        var entities = reflections.getTypesAnnotatedWith(Entity.class);
        var valueObjects = reflections.getTypesAnnotatedWith(ValueObject.class);
        var repositories = reflections.getTypesAnnotatedWith(Repository.class);

        var diagram = new StringBuilder();
        diagram.append("@startuml domain-model\n");
        diagram.append("!include <C4/C4_Container>\n\n");
        diagram.append("title Bookmark Application - Domain Model (Generated from jMolecules)\n\n");
        diagram.append("package \"Domain Layer\" {\n");

        // Add entities
        for (var entity : entities) {
            diagram.append("    class ").append(entity.getSimpleName()).append(" <<Entity>> {\n");
            for (var field : entity.getDeclaredFields()) {
                if (!field.isSynthetic()) {
                    diagram.append("        -").append(field.getName()).append(": ").append(field.getType().getSimpleName()).append("\n");
                }
            }
            diagram.append("    }\n\n");
        }

        // Add value objects
        for (var valueObject : valueObjects) {
            diagram.append("    class ").append(valueObject.getSimpleName()).append(" <<ValueObject>> {\n");
            for (var field : valueObject.getDeclaredFields()) {
                if (!field.isSynthetic()) {
                    diagram.append("        -").append(field.getName()).append(": ").append(field.getType().getSimpleName()).append("\n");
                }
            }
            diagram.append("    }\n\n");
        }

        // Add repositories
        for (var repository : repositories) {
            diagram.append("    interface ").append(repository.getSimpleName()).append(" <<Repository>> {\n");
            for (var method : repository.getDeclaredMethods()) {
                if (!method.isSynthetic()) {
                    diagram.append("        +").append(method.getName()).append("(): ").append(method.getReturnType().getSimpleName()).append("\n");
                }
            }
            diagram.append("    }\n\n");
        }

        // Add relationships (simplified - based on field types)
        for (var entity : entities) {
            for (var field : entity.getDeclaredFields()) {
                if (valueObjects.contains(field.getType())) {
                    diagram.append("    ").append(entity.getSimpleName()).append(" *-- ").append(field.getType().getSimpleName()).append("\n");
                }
            }
        }

        diagram.append("}\n\n@enduml");

        Files.writeString(outputDir.resolve("domain-model.puml"), diagram.toString());
    }

    private void generateOnionArchitectureDiagram(Reflections reflections, Path outputDir) throws IOException {
        var entities = reflections.getTypesAnnotatedWith(Entity.class);
        var valueObjects = reflections.getTypesAnnotatedWith(ValueObject.class);
        var repositories = reflections.getTypesAnnotatedWith(Repository.class);
        var applicationServices = reflections.getTypesAnnotatedWith(ApplicationServiceRing.class);

        var diagram = new StringBuilder();
        diagram.append("@startuml onion-architecture\n");
        diagram.append("!include <C4/C4_Container>\n\n");
        diagram.append("title Bookmark Application - Onion Architecture (Generated from jMolecules)\n\n");

        diagram.append("package \"Domain Layer\" {\n");
        for (var entity : entities) {
            diagram.append("    class ").append(entity.getSimpleName()).append(" <<Entity>>\n");
        }
        for (var valueObject : valueObjects) {
            diagram.append("    class ").append(valueObject.getSimpleName()).append(" <<Value Object>>\n");
        }
        for (var repository : repositories) {
            diagram.append("    interface ").append(repository.getSimpleName()).append(" <<Repository>>\n");
        }
        diagram.append("}\n\n");

        diagram.append("package \"Application Layer\" {\n");
        for (var service : applicationServices) {
            diagram.append("    class ").append(service.getSimpleName()).append(" <<Application Service>>\n");
        }
        diagram.append("}\n\n");

        diagram.append("package \"Infrastructure Layer\" {\n");
        diagram.append("    note \"Repository implementations and controllers\\nwould be detected here if annotated\"\n");
        diagram.append("}\n\n");

        // Add basic relationships
        for (var service : applicationServices) {
            for (var repository : repositories) {
                diagram.append(service.getSimpleName()).append(" --> ").append(repository.getSimpleName()).append("\n");
            }
        }

        diagram.append("\n@enduml");

        Files.writeString(outputDir.resolve("onion-architecture.puml"), diagram.toString());
    }

    private void generateC4ContextDiagram(Path outputDir) throws IOException {
        var diagram = """
            @startuml c4-context
            !include <C4/C4_Context>

            title Bookmark Application - C4 Context Diagram

            Person(user, "User", "A person who wants to manage bookmarks")

            System(bookmarkApp, "Bookmark Application", "Allows users to create and manage bookmarks")

            System_Ext(browser, "Web Browser", "User's web browser")
            System_Ext(database, "SQL Server Database", "Stores bookmark data")

            Rel(user, browser, "Uses")
            Rel(browser, bookmarkApp, "Makes API calls to", "HTTPS/REST")
            Rel(bookmarkApp, database, "Reads from and writes to", "JDBC")

            @enduml
            """;

        Files.writeString(outputDir.resolve("c4-context.puml"), diagram);
    }

    private void generateC4ContainerDiagram(Path outputDir) throws IOException {
        var diagram = """
            @startuml c4-container
            !include <C4/C4_Container>

            title Bookmark Application - C4 Container Diagram

            Person(user, "User", "A person who wants to manage bookmarks")

            System_Boundary(bookmarkSystem, "Bookmark Application") {
                Container(webApp, "Spring Boot Web Application", "Java 24, Spring Boot", "Provides REST API for bookmark management")
                Container(database, "Database", "SQL Server", "Stores bookmark data")
            }

            Rel(user, webApp, "Makes API calls to", "HTTPS/REST")
            Rel(webApp, database, "Reads from and writes to", "JDBC")

            @enduml
            """;

        Files.writeString(outputDir.resolve("c4-container.puml"), diagram);
    }
}