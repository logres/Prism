package com.prism.music

import com.prism.music.ui.tv.TvYouTube
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TvYouTubeTest {
    private val id = "a_a-A123456"
    private val watch = "https://www.youtube.com/watch?v=$id"

    @Test fun usesTvWatchLinks() {
        assertEquals(watch, TvYouTube.watchUrl(id, null))
        assertEquals("$watch&list=PL123456789", TvYouTube.watchUrl(id, "VLPL123456789"))
        assertEquals("$watch&list=RD123456789", TvYouTube.watchUrl(id, "RD123456789"))
    }

    @Test fun neverForwardsPrivateIdsOrExtraParameters() {
        assertNull(TvYouTube.watchUrl("local:44", null))
        assertNull(TvYouTube.watchUrl("$id&x=1", null))
        assertEquals(watch, TvYouTube.watchUrl(id, "PL123456789&x=1"))
        assertEquals(watch, TvYouTube.watchUrl(id, "prism:123456"))
        assertEquals(watch, TvYouTube.watchUrl(id, "MPRE123456"))
    }
}
