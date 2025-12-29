package com.example.shell;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.shell.command.annotation.Command;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Demonstrates reflection usage with GraalVM native image support.
 *
 * Key Concepts:
 * - RuntimeHintsRegistrar: Register types that need reflection support in native images
 * - The @ImportRuntimeHints annotation links the hints to this component
 * - Without these hints, reflection would fail in GraalVM native images
 *
 * GraalVM performs static analysis at compile time and removes "unused" code.
 * Reflection accesses are not visible during static analysis, so we must
 * explicitly tell GraalVM what types we'll reflect upon.
 */
@Component
@Command(group = "Demo Commands")
@ImportRuntimeHints(ReflectionDemo.ReflectionHints.class)
public class ReflectionDemo {

    /**
     * Inner class for demonstration - will be reflected upon.
     */
    public static class DemoClass {
        private String name;
        private int value;

        public void sayHello() {
            System.out.println("Hello from DemoClass!");
        }

        public void processData(String data) {
            System.out.println("Processing: " + data);
        }

        public int calculate(int a, int b) {
            return a + b;
        }
    }

    /**
     * Demonstrate reflection capabilities.
     * This works on both JRE and GraalVM native image because
     * we've registered the DemoClass in RuntimeHints.
     *
     * @return Information about the reflected class
     */
    @Command(command = "reflect", description = "Demonstrate reflection on a class")
    public String demonstrateReflection() {
        StringBuilder sb = new StringBuilder();
        sb.append("🔍 Reflection Demonstration\n");
        sb.append("═══════════════════════════════════════\n\n");

        try {
            // Get class metadata using reflection
            Class<?> demoClass = DemoClass.class;

            sb.append("📦 Class Information:\n");
            sb.append(String.format("   Name: %s\n", demoClass.getName()));
            sb.append(String.format("   Simple Name: %s\n\n", demoClass.getSimpleName()));

            // Get declared fields
            sb.append("📋 Declared Fields:\n");
            Arrays.stream(demoClass.getDeclaredFields())
                    .forEach(field -> sb.append(String.format("   - %s: %s\n",
                            field.getName(), field.getType().getSimpleName())));

            // Get declared methods
            sb.append("\n🔧 Declared Methods:\n");
            Arrays.stream(demoClass.getDeclaredMethods())
                    .forEach(method -> {
                        String params = Arrays.stream(method.getParameterTypes())
                                .map(Class::getSimpleName)
                                .collect(Collectors.joining(", "));
                        sb.append(String.format("   - %s(%s): %s\n",
                                method.getName(),
                                params,
                                method.getReturnType().getSimpleName()));
                    });

            sb.append("\n✅ Reflection successful!");
            sb.append("\n   (This works in GraalVM native image because of RuntimeHints)");

        } catch (Exception e) {
            sb.append("❌ Reflection failed: ").append(e.getMessage());
            sb.append("\n   This typically happens when RuntimeHints are not configured");
        }

        return sb.toString();
    }

    /**
     * Demonstrate dynamic method invocation via reflection.
     *
     * @return Result of dynamic method invocation
     */
    @Command(command = "invoke", description = "Demonstrate dynamic method invocation")
    public String demonstrateInvocation() {
        StringBuilder sb = new StringBuilder();
        sb.append("⚡ Dynamic Method Invocation Demo\n");
        sb.append("═══════════════════════════════════════\n\n");

        try {
            // Create instance via reflection
            Class<?> demoClass = DemoClass.class;
            Object instance = demoClass.getDeclaredConstructor().newInstance();

            // Get the calculate method
            Method calculateMethod = demoClass.getDeclaredMethod("calculate", int.class, int.class);

            // Invoke it
            Object result = calculateMethod.invoke(instance, 15, 27);

            sb.append("1️⃣ Created instance: DemoClass via reflection\n");
            sb.append("2️⃣ Found method: calculate(int, int)\n");
            sb.append(String.format("3️⃣ Invoked: calculate(15, 27) = %s\n\n", result));

            sb.append("✅ Dynamic invocation successful!");

        } catch (Exception e) {
            sb.append("❌ Invocation failed: ").append(e.getMessage());
        }

        return sb.toString();
    }

    /**
     * RuntimeHintsRegistrar implementation to support GraalVM native images.
     *
     * This class is executed at build time during AOT (Ahead-of-Time) compilation.
     * It tells GraalVM which types need reflection support.
     *
     * Without this, the native image would not include reflection metadata
     * for DemoClass, causing runtime failures.
     */
    static class ReflectionHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
            // Register DemoClass for full reflection support
            hints.reflection().registerType(
                    DemoClass.class,
                    // Register all public methods, declared methods, fields, and constructors
                    hint -> hint
                            .withMembers(
                                    org.springframework.aot.hint.MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                                    org.springframework.aot.hint.MemberCategory.INVOKE_DECLARED_METHODS,
                                    org.springframework.aot.hint.MemberCategory.DECLARED_FIELDS
                            )
            );
        }
    }
}
