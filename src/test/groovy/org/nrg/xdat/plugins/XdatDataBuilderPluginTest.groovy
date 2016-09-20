/*
 * xdat-data-builder: org.nrg.xdat.plugins.XdatDataBuilderPluginTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.plugins

import org.junit.Test
import org.gradle.testfixtures.ProjectBuilder
import org.gradle.api.Project
import org.nrg.xdat.tasks.XdatDataBuilderTask

import static org.junit.Assert.*

class XdatDataBuilderPluginTest {
    @Test
    public void xdatPluginAddsXdatDataBuilderTaskToProject() {
        Project project = ProjectBuilder.builder().build()
        project.pluginManager.apply XdatDataBuilderPlugin

        assertTrue(project.tasks.xdatDataBuilder instanceof XdatDataBuilderTask)
    }
}
