///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package org.checkstyle.packaging;

import static com.google.common.truth.Truth.assertWithMessage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

public class PackagedJarTest {

    private static final String ARTIFACT_BASE = System.getProperty("checkstyle.test.artifactBase");
    private static final String VERSION = System.getProperty("checkstyle.test.version");
    private static final String CHECKSTYLE_PACKAGE = "com/puppycrawl/tools/checkstyle/";

    /**
     * Verifies the compiled module and bundled configuration in the published JAR.
     *
     * @throws IOException if the JAR cannot be opened.
     */
    @Test
    public void testMainJar() throws IOException {
        try (JarFile jar = new JarFile(ARTIFACT_BASE + ".jar")) {
            assertWithMessage("Implementation version")
                    .that(jar.getManifest().getMainAttributes().getValue("Implementation-Version"))
                    .isEqualTo(VERSION);
            assertWithMessage("Java module descriptor")
                    .that(jar.getJarEntry("module-info.class"))
                    .isNotNull();
            assertWithMessage("Checkstyle CLI")
                    .that(jar.getJarEntry(CHECKSTYLE_PACKAGE + "Main.class"))
                    .isNotNull();
            assertWithMessage("Built-in Checkstyle configuration")
                    .that(jar.getJarEntry("google_checks.xml"))
                    .isNotNull();
        }
    }

    /**
     * Verifies the separate artifact that contains compiled tests.
     *
     * @throws IOException if the JAR cannot be opened.
     */
    @Test
    public void testTestsJar() throws IOException {
        try (JarFile jar = new JarFile(ARTIFACT_BASE + "-tests.jar")) {
            assertWithMessage("Module name of the tests artifact")
                    .that(jar.getManifest().getMainAttributes().getValue("Automatic-Module-Name"))
                    .isEqualTo("com.puppycrawl.tools.checkstyle.tests");
            assertWithMessage("Compiled test class")
                    .that(jar.getJarEntry(CHECKSTYLE_PACKAGE + "CheckerTest.class"))
                    .isNotNull();
        }
    }

    /**
     * Verifies that both published source JARs contain their expected Java sources.
     *
     * @throws IOException if either JAR cannot be opened.
     */
    @Test
    @DisabledIfSystemProperty(named = "maven.source.skip", matches = "true")
    public void testSourceJars() throws IOException {
        try (JarFile sources = new JarFile(ARTIFACT_BASE + "-sources.jar");
             JarFile testSources = new JarFile(ARTIFACT_BASE + "-test-sources.jar")) {
            assertWithMessage("Java module descriptor source")
                    .that(sources.getJarEntry("module-info.java"))
                    .isNotNull();
            assertWithMessage("Checkstyle source class")
                    .that(sources.getJarEntry(CHECKSTYLE_PACKAGE + "Checker.java"))
                    .isNotNull();
            assertWithMessage("Checkstyle test source class")
                    .that(testSources.getJarEntry(CHECKSTYLE_PACKAGE + "CheckerTest.java"))
                    .isNotNull();
        }
    }

    /**
     * Verifies that the assembly JAR launches with its bundled dependencies.
     *
     * @param tempDir the directory for the command output.
     * @throws Exception if the command cannot be run or its output cannot be read.
     */
    @Test
    @EnabledIfSystemProperty(named = "checkstyle.test.assembly", matches = "true")
    public void testStandaloneJar(@TempDir Path tempDir) throws Exception {
        final Path output = tempDir.resolve("checkstyle-output.txt");
        final String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        final Process process = new ProcessBuilder(java, "-jar", ARTIFACT_BASE + "-all.jar",
                "--version")
                .redirectErrorStream(true)
                .redirectOutput(output.toFile())
                .start();
        try {
            assertWithMessage("Standalone Checkstyle timed out")
                    .that(process.waitFor(30, TimeUnit.SECONDS))
                    .isTrue();
            final String result = Files.readString(output, StandardCharsets.UTF_8);
            assertWithMessage("Standalone Checkstyle exit code, output: %s", result)
                    .that(process.exitValue())
                    .isEqualTo(0);
            assertWithMessage("Standalone Checkstyle version")
                    .that(result.strip())
                    .isEqualTo("Checkstyle version: " + VERSION);
        }
        finally {
            process.destroyForcibly();
        }
    }

}
