/*
 * xdat-data-builder: org.nrg.xdat.plugins.XdatDataBuilderPlugin
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.plugins

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.compile.JavaCompile
import org.nrg.xdat.tasks.XdatDataBuilderBeanJarTask
import org.nrg.xdat.tasks.XdatDataBuilderGenerateSourceTask

class XdatDataBuilderPlugin implements Plugin<Project> {
    void apply(Project project) {
        def XdatDataBuilderGenerateSourceTask xdatDataBuilder = project.task('xdatDataBuilder', type: XdatDataBuilderGenerateSourceTask) as XdatDataBuilderGenerateSourceTask

        // Set the primary compileJava task to depend on generate source.
        (project.tasks.find { def Task task -> task.name == "compileJava" } as JavaCompile).with {
            dependsOn xdatDataBuilder
            source xdatDataBuilder.java
        }

        // Set the primary jar task to depend on bean jar task.
        project.tasks.find { def Task task -> task.name == "jar" }.dependsOn project.task('xdatBeanJar', type: XdatDataBuilderBeanJarTask)
    }
}
