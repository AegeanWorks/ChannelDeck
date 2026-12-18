package com.m3u.data.repository

import com.m3u.data.database.model.Channel
import kotlin.test.Test
import kotlin.test.assertEquals

class ProviderRestoreIdentityTest {
    @Test
    fun `existing provider rows are reused by relation id`() {
        val lookup = providerChannelIdsByRelationId(
            listOf(
                providerChannel(id = 7, relationId = "remote-7"),
                providerChannel(id = 9, relationId = "remote-9"),
            )
        )

        assertEquals(
            7,
            providerChannel(id = 1_000, relationId = "remote-7")
                .withRestoredProviderChannelId(lookup)
                .id,
        )
    }

    @Test
    fun `unknown or blank relation ids allocate fresh provider channel ids`() {
        val lookup = providerChannelIdsByRelationId(
            listOf(
                providerChannel(id = 7, relationId = "remote-7"),
                providerChannel(id = 8, relationId = "   "),
            )
        )

        assertEquals(
            0,
            providerChannel(id = 1_000, relationId = "other")
                .withRestoredProviderChannelId(lookup)
                .id,
        )
        assertEquals(
            0,
            providerChannel(id = 1_000, relationId = null)
                .withRestoredProviderChannelId(lookup)
                .id,
        )
        assertEquals(setOf("remote-7"), lookup.keys)
    }

    @Test
    fun `first provider row wins when relation id duplicates exist`() {
        val lookup = providerChannelIdsByRelationId(
            listOf(
                providerChannel(id = 7, relationId = "duplicate"),
                providerChannel(id = 11, relationId = "duplicate"),
            )
        )

        assertEquals(7, lookup["duplicate"])
    }

    private fun providerChannel(id: Int, relationId: String?) = Channel(
        id = id,
        url = Channel.URL_DYNAMIC,
        category = "Live",
        title = "Channel $id",
        playlistUrl = "m3u-provider://account/restored-account/live",
        relationId = relationId,
    )
}
