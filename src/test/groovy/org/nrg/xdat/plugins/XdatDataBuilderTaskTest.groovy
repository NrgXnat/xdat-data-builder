package org.nrg.xdat.tasks

import org.junit.Test
import org.gradle.testfixtures.ProjectBuilder
import org.gradle.api.Project
import org.nrg.xdat.tasks.XdatDataBuilderTask

import static org.junit.Assert.*

class XdatDataBuilderTaskTest {
    @Test
    public void canAddTaskToProject() {
        Project project = ProjectBuilder.builder().build()
        def task = project.task('xdatDataBuilder', type: XdatDataBuilderTask)
        assertTrue(task instanceof XdatDataBuilderTask)
    }
}
