package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class WidgetRemoteViewsResourcesTest {
    private val supportedRemoteViewsClasses = setOf(
        "AdapterViewFlipper",
        "AnalogClock",
        "Button",
        "CheckBox",
        "Chronometer",
        "FrameLayout",
        "GridLayout",
        "GridView",
        "ImageButton",
        "ImageView",
        "LinearLayout",
        "ListView",
        "ProgressBar",
        "RadioButton",
        "RadioGroup",
        "RelativeLayout",
        "StackView",
        "Switch",
        "TextClock",
        "TextView",
        "ViewFlipper",
    )

    @Test
    fun widgetLayoutsUseOnlyAndroidRemoteViewsSupportedClasses() {
        val layouts = listOf(
            "widget_prayer_times.xml",
            "widget_mushaf_progress.xml",
            "widget_tasbih.xml",
        )
        layouts.forEach { layoutName ->
            val file = sourceFile("app/src/main/res/layout/$layoutName")
            val nodes = parse(file).getElementsByTagName("*")
            for (index in 0 until nodes.length) {
                val element = nodes.item(index) as Element
                assertTrue(
                    "$layoutName uses unsupported RemoteViews class ${element.tagName}",
                    element.tagName.substringAfterLast('.') in supportedRemoteViewsClasses,
                )
            }
        }
    }

    @Test
    fun everyWidgetDeclaresItsScalablePickerPreview() {
        val previews = mapOf(
            "prayer_times_widget_info.xml" to "@layout/widget_prayer_times",
            "mushaf_progress_widget_info.xml" to "@layout/widget_mushaf_progress",
            "tasbih_widget_info.xml" to "@layout/widget_tasbih",
        )
        previews.forEach { (fileName, expectedLayout) ->
            val root = parse(sourceFile("app/src/main/res/xml/$fileName")).documentElement
            assertEquals(
                expectedLayout,
                root.getAttributeNS("http://schemas.android.com/apk/res/android", "previewLayout"),
            )
        }
    }

    @Test
    fun tasbihLayoutKeepsOnlyTitleResetAndCount() {
        val xml = sourceFile("app/src/main/res/layout/widget_tasbih.xml").readText()
        assertTrue(xml.contains("@+id/tasbih_widget_title"))
        assertTrue(xml.contains("@+id/tasbih_widget_reset"))
        assertTrue(xml.contains("@+id/tasbih_widget_count"))
        assertFalse(xml.contains("tasbih_widget_phrase"))
        assertFalse(xml.contains("tasbih_widget_rounds"))
        assertFalse(xml.contains("tasbih_widget_hint"))
    }

    private fun parse(file: File) = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
    }.newDocumentBuilder().parse(file)

    private fun sourceFile(relativePath: String): File {
        var directory: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
        for (attempt in 0 until 8) {
            val current = directory ?: break
            val candidate = File(current, relativePath)
            if (candidate.isFile) return candidate
            directory = current.parentFile
        }
        throw IllegalStateException("Could not locate source resource: $relativePath")
    }
}
