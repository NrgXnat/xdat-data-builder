package org.nrg.xdat.build.utilities

import groovy.ant.FileNameFinder
import org.gradle.api.Project
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.compile.JavaCompile

class Decorators {
    static def initialize() {
        Project.metaClass.javaCompileTasks = { -> getTasksOfType(delegate as Project, JavaCompile.class) }
        Project.metaClass.jarTasks = { -> getTasksOfType(delegate as Project, Jar.class) }
        File.metaClass.getSchemas = { ->
            !(delegate as File).exists() ? Collections.<String>emptyList() : new FileNameFinder().getFileNames((delegate as File).absolutePath, "*/*.xsd")
        }
        File.metaClass.hasSchemas = { ->
            !(delegate as File).schemas.isEmpty()
        }
    }

    static <T> Set<T> getTasksOfType(Project project, Class<T> type) {
        project.tasks.findAll { task -> type.isAssignableFrom task.class }.collect { task -> type.cast(task) }
    }
}
