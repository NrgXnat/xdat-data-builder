/*
 * xdat-data-builder: org.nrg.xdat.tasks.XdatDataBuilderTask
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.tasks

import org.apache.commons.io.FileUtils
import org.gradle.api.DefaultTask
import org.gradle.api.file.FileCollection
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.SkipWhenEmpty
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskAction
import org.nrg.xft.generators.GenerateResources

import java.nio.file.Paths

class XdatDataBuilderGenerateSourceTask extends DefaultTask {
    private File schemaFolder
    private FileCollection sourceFiles;
    private File generatedJava
    private File generatedResources

    public XdatDataBuilderGenerateSourceTask() {
        // Set group and description
        group = "xnat"
        description = "Generates Java, Velocity, and other resources from XNAT datatype-definition schemas."

        // Everything will be generated under this folder.
        def generated = Paths.get project.buildDir.absolutePath, "xnat-generated"
        generatedJava = generated.resolve("src/main/java").toFile()
        generatedResources = generated.resolve("src/main/resources").toFile()

        schemaFolder = new File("src/main/resources/schemas")
        def fileTree = project.fileTree("src/main/resources").with {
            include("schemas/**/*.xsd")
        }
        sourceFiles = project.files(fileTree)
    }

    @InputFiles
    @SkipWhenEmpty
    public FileCollection getSourceFiles() {
        return sourceFiles;
    }

    @TaskAction
    def process() {
        if (sourceFiles.files.size() == 0) {
            logger.warn "No schemas found to generate resources for"
        } else {
            // Delete generated resources if they exist
            if (generatedJava.exists()) {
                FileUtils.deleteDirectory(generatedJava);
            }
            if (generatedResources.exists()) {
                FileUtils.deleteDirectory(generatedResources);
            }

            // Each type of content is generated into a particular location.
            def resourcePath = Paths.get(generatedResources.toURI())
            def templates = resourcePath.resolve("META-INF/resources/base-templates/screens").toFile()
            def schemas = resourcePath.resolve("schemas").toFile()

            //copy schemas to destination (including display docs if they are there)
            FileUtils.copyDirectory(schemaFolder, schemas, new FileFilter() {
                @Override
                boolean accept(final File pathname) {
                    return pathname.directory || pathname.name =~ /^.*\.(xml|xsd)/
                }
            })

            // Where customized classes are defined (like customized Base*.java)
            def javaSources = new File(project.projectDir.absolutePath, "src/main/java")

            // Generate the resources in the destination
            new GenerateResources(project.name,
                    generatedResources.absolutePath,
                    generatedJava.absolutePath,
                    templates.absolutePath,
                    javaSources.absolutePath,
                    generatedJava.absolutePath,
                    generatedResources.absolutePath).process();

            def sourceSets = (SourceSetContainer) project.properties.get("sourceSets")
            def mainSourceSet = sourceSets.getByName("main")
            def javaSourceSet = mainSourceSet.java
            def resourcesSourceSet = mainSourceSet.resources

            javaSourceSet.srcDirs += generatedJava;
            resourcesSourceSet.srcDirs += generatedResources;
        }
    }
}
