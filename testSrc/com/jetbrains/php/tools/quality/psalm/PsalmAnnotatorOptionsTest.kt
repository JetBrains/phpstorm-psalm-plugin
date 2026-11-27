package com.jetbrains.php.tools.quality.psalm

import com.intellij.openapi.application.runReadActionBlocking
import com.intellij.platform.testFramework.junit5.codeInsight.fixture.codeInsightFixture
import com.intellij.platform.testFramework.junit5.codeInsight.fixture.codeInsightProjectFixture
import com.intellij.profile.codeInspection.InspectionProfileManager
import com.intellij.testFramework.junit5.TestApplication
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@TestApplication
class PsalmAnnotatorOptionsTest {
  private val projectFixture = codeInsightProjectFixture()
  private val myFixture by codeInsightFixture(projectFixture)
  private val project get() = myFixture.project

  @BeforeEach
  fun setUp() {
    PsalmConfigurationManager.getInstance(myFixture.project).getOrCreateLocalSettings().toolPath = "psalm"
    myFixture.configureByText("file.php", "<?php")
    myFixture.enableInspections(PsalmGlobalInspection())
  }

  @Test
  fun testFileFollowsTheOutputFlags() {
    val annotator = PsalmAnnotatorProxy.INSTANCE
    val profileName = InspectionProfileManager.getInstance(project).currentProfile.name
    val info = runReadActionBlocking { annotator.collectAnnotatorInfo(myFixture.file, myFixture.editor, project, profileName, false) }
    val options = annotator.getOptions("/tmp/file.php", info)!!
    assertTrue(options.containsAll(listOf("--output-format=checkstyle", "--monochrome")), options.toString())
    assertEquals("/tmp/file.php", options.last())
  }
}
