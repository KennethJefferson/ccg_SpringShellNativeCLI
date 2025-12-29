package com.example.shell;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

/**
 * Global RuntimeHints configuration for GraalVM native image support.
 *
 * This class registers resources and types that need to be available
 * at runtime in the native image. GraalVM performs aggressive dead code
 * elimination, so anything not statically reachable must be registered.
 *
 * Categories of hints:
 * 1. RESOURCES - Files from the classpath (config files, templates, etc.)
 * 2. REFLECTION - Classes that are accessed via reflection
 * 3. PROXIES - JDK dynamic proxy interfaces
 * 4. SERIALIZATION - Classes that are serialized/deserialized
 * 5. JNI - Classes accessed via Java Native Interface
 *
 * Spring AOT automatically registers most Spring-related hints,
 * but application-specific resources must be registered manually.
 */
@Configuration
@ImportRuntimeHints(NativeImageHints.ApplicationHints.class)
public class NativeImageHints {

    /**
     * RuntimeHintsRegistrar for application-specific resources and types.
     *
     * Executed at compile time during the AOT phase.
     * The generated hints are written to JSON configuration files
     * that GraalVM uses during native image compilation.
     */
    static class ApplicationHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
            // ═══════════════════════════════════════
            // RESOURCE HINTS
            // ═══════════════════════════════════════

            // Register the welcome.txt resource file
            // Without this, the file would not be included in the native image
            hints.resources().registerPattern("welcome.txt");

            // Register application properties (usually automatic, but explicit is safer)
            hints.resources().registerPattern("application.properties");

            // If you had additional resource patterns:
            // hints.resources().registerPattern("templates/*.html");
            // hints.resources().registerPattern("static/**");
            // hints.resources().registerPattern("messages*.properties");


            // ═══════════════════════════════════════
            // REFLECTION HINTS
            // ═══════════════════════════════════════

            // Example: If you had a POJO that's serialized/deserialized dynamically
            // hints.reflection().registerType(MyPojo.class,
            //     hint -> hint.withMembers(
            //         MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
            //         MemberCategory.INVOKE_PUBLIC_METHODS,
            //         MemberCategory.DECLARED_FIELDS
            //     )
            // );


            // ═══════════════════════════════════════
            // PROXY HINTS
            // ═══════════════════════════════════════

            // JDK proxies are used by Spring AOP, transactions, etc.
            // Most are handled automatically, but if you create custom proxies:
            // hints.proxies().registerJdkProxy(MyInterface.class);


            // ═══════════════════════════════════════
            // SERIALIZATION HINTS
            // ═══════════════════════════════════════

            // If you use Java serialization (ObjectOutputStream, etc.)
            // hints.serialization().registerType(MySerializableClass.class);


            // ═══════════════════════════════════════
            // JNI HINTS
            // ═══════════════════════════════════════

            // If you use JNI (Java Native Interface)
            // hints.jni().registerType(MyJniClass.class);
        }
    }
}
