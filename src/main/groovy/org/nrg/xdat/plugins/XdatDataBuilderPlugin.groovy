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
import org.nrg.xdat.tasks.XdatDataBuilderTask

class XdatDataBuilderPlugin implements Plugin<Project> {
    void apply(Project project) {
        def Task xdatDataBuilder = project.task('xdatDataBuilder', type: XdatDataBuilderTask)
        project.tasks.withType(JavaCompile) { def JavaCompile task ->
            task.dependsOn xdatDataBuilder
        }
    }
}
