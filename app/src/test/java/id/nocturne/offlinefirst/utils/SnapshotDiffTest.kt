package id.nocturne.offlinefirst.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class SnapshotDiffTest {

    @Test
    fun `hanya field yang berubah yang ditampilkan`() {
        val before = """{"sku":"A","name":"Kardus","qty":100,"unit":"pcs","location":"A-01","note":null,"status":"ACTIVE"}"""
        val after = """{"sku":"A","name":"Kardus","qty":90,"unit":"pcs","location":"A-01","note":null,"status":"ACTIVE"}"""
        assertEquals(listOf(FieldChange("Qty", "100", "90")), SnapshotDiff.diff(before, after))
    }

    @Test
    fun `judul memakai snapshot terbaru, fallback ke before saat purge`() {
        val before = """{"sku":"A","name":"Kardus"}"""
        assertEquals("A · Kardus", SnapshotDiff.title(before, null))
    }
}
