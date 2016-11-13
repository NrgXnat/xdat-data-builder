/*
 * xdat-data-builder: /Users/rherrick/Development/XNAT/1.7/plugins/xdat-data-builder/src/main/groovy/org/nrg/xdat/tasks/XdatDataBuilderBeanJarTask.groovy
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.tasks

import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.bundling.Jar

class XdatDataBuilderBeanJarTask extends Jar {
    XdatDataBuilderBeanJarTask() {
        // Set group and description
        group = "xnat"
        description = "Generates Java, Velocity, and other resources from XNAT datatype-definition schemas."

        // Set basename for this to include "-beans"
        baseName = "${project.name}-beans"
    }

    @TaskAction
    def process() {
        // Set a specific source set to include just bean and model classes.
        def sourceSets = (SourceSetContainer) project.properties.get("sourceSets")
        if (sourceSets) {
            def mainSourceSet = sourceSets.getByName("main")
            from mainSourceSet.output
            includes = ["org/nrg/xdat/bean/**", "org/nrg/xdat/models/**"]
        }

        project.tasks.withType(Jar).findAll { def Jar jar ->
            jar.name.matches("^(jar|[a-zA-Z0-9]*[bB]eanJar)\$")
        }.each { def Jar jar ->
            project.artifacts.add('archives', jar.archivePath)
        }
    }
}
