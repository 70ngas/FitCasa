package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Test

/** La comparación de versiones decide si se ofrece una actualización. */
class AppUpdaterTest {

  @Test
  fun versionMasNuevaEsMayor() {
    assertEquals(1, AppUpdater.compareVersions("0.8.2", "0.8.1"))
    assertEquals(1, AppUpdater.compareVersions("0.9.0", "0.8.9"))
    assertEquals(1, AppUpdater.compareVersions("1.0.0", "0.99.99"))
  }

  @Test
  fun versionViejaEsMenor() {
    assertEquals(-1, AppUpdater.compareVersions("0.8.1", "0.8.2"))
    assertEquals(-1, AppUpdater.compareVersions("0.8.9", "0.9.0"))
  }

  @Test
  fun mismaVersionEsIgual() {
    assertEquals(0, AppUpdater.compareVersions("0.8.1", "0.8.1"))
    assertEquals(0, AppUpdater.compareVersions("v0.8.1", "0.8.1"))
    assertEquals(0, AppUpdater.compareVersions("0.8", "0.8.0"))
  }

  @Test
  fun prefijoVSufijosNoAfectan() {
    assertEquals(1, AppUpdater.compareVersions("v0.8.2", "0.8.1"))
    assertEquals(0, AppUpdater.compareVersions("0.8.2-beta", "0.8.2"))
  }
}
