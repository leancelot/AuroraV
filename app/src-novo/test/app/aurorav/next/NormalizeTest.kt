package app.aurorav.next

import org.junit.Assert.assertEquals
import org.junit.Test

class NormalizeTest {
    @Test fun removeAcentosECaixa() {
        assertEquals("camera", normalize("Câmera"))
        assertEquals("musica", normalize("MÚSICA"))
    }
}
