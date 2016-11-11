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
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskAction
import org.nrg.xft.generators.GenerateResources

import java.nio.file.Paths

class XdatDataBuilderGenerateSourceTask extends DefaultTask {
    def File java
    def File resources

    public XdatDataBuilderGenerateSourceTask() {
        // Set group and description
        group = "xnat"
        description = "Generates Java, Velocity, and other resources from XNAT datatype-definition schemas."

        // Everything will be generated under this folder.
        def generated = Paths.get project.buildDir.absolutePath, "xnat-generated"
        java = generated.resolve("src/main/java").toFile()
        resources = generated.resolve("src/main/resources").toFile()
    }

    @TaskAction
    def process() {
        // Where schema are located
        def schemaSources = Paths.get(project.projectDir.absolutePath, "src/main/resources/schemas").toFile()

        if (!schemaSources.exists()) {
            logger.warn "No schemas found to generate resources for"
        } else {
            // Delete generated resources if they exist
            if (java.exists()) {
                FileUtils.deleteDirectory(java);
            }
            if (resources.exists()) {
                FileUtils.deleteDirectory(resources);
            }

            // Each type of content is generated into a particular location.
            def resourcePath = Paths.get(resources.toURI())
            def templates = resourcePath.resolve("META-INF/resources/base-templates/screens").toFile()
            def schemas = resourcePath.resolve("schemas").toFile()

            //copy schemas to destination (including display docs if they are there)
            FileUtils.copyDirectory(schemaSources, schemas, new FileFilter() {
                @Override
                boolean accept(final File pathname) {
                    return pathname.directory || pathname.name =~ /^.*\.(xml|xsd)/
                }
            })

            // Where customized classes are defined (like customized Base*.java)
            def javaSources = new File(project.projectDir.absolutePath, "src/main/java")

            // Generate the resources in the destination
            new GenerateResources(project.name, resources.absolutePath, java.absolutePath, templates.absolutePath, javaSources.absolutePath, java.absolutePath, resources.absolutePath).process();

            def sourceSets = (SourceSetContainer) project.properties.get("sourceSets")
            def mainSourceSet = sourceSets.getByName("main")
            def javaSourceSet = mainSourceSet.java
            def resourcesSourceSet = mainSourceSet.resources

            javaSourceSet.srcDirs += java;
            resourcesSourceSet.srcDirs += resources;
        }
    }
}
