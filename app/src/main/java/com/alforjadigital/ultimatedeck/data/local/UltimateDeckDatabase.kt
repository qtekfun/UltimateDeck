// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.data.local

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import com.alforjadigital.ultimatedeck.data.local.dao.AccountDao
import com.alforjadigital.ultimatedeck.data.local.dao.AttachmentDao
import com.alforjadigital.ultimatedeck.data.local.dao.BoardDao
import com.alforjadigital.ultimatedeck.data.local.dao.BoardMemberDao
import com.alforjadigital.ultimatedeck.data.local.dao.CardDao
import com.alforjadigital.ultimatedeck.data.local.dao.CardDetailDao
import com.alforjadigital.ultimatedeck.data.local.dao.CardLocalEditDao
import com.alforjadigital.ultimatedeck.data.local.dao.CardSnapshotDao
import com.alforjadigital.ultimatedeck.data.local.dao.CredentialsDao
import com.alforjadigital.ultimatedeck.data.local.dao.LabelDao
import com.alforjadigital.ultimatedeck.data.local.dao.LocalIdDao
import com.alforjadigital.ultimatedeck.data.local.dao.PendingOperationDao
import com.alforjadigital.ultimatedeck.data.local.dao.PendingOperationRetryDao
import com.alforjadigital.ultimatedeck.data.local.dao.ReminderDao
import com.alforjadigital.ultimatedeck.data.local.dao.ShownReminderDao
import com.alforjadigital.ultimatedeck.data.local.dao.StackDao
import com.alforjadigital.ultimatedeck.data.local.dao.UserDao
import com.alforjadigital.ultimatedeck.data.local.entity.AccountCredentialsEntity
import com.alforjadigital.ultimatedeck.data.local.entity.AccountEntity
import com.alforjadigital.ultimatedeck.data.local.entity.AttachmentEntity
import com.alforjadigital.ultimatedeck.data.local.entity.BoardEntity
import com.alforjadigital.ultimatedeck.data.local.entity.BoardMemberCrossRef
import com.alforjadigital.ultimatedeck.data.local.entity.CardAssigneeCrossRef
import com.alforjadigital.ultimatedeck.data.local.entity.CardEntity
import com.alforjadigital.ultimatedeck.data.local.entity.CardLabelCrossRef
import com.alforjadigital.ultimatedeck.data.local.entity.CardServerSnapshotEntity
import com.alforjadigital.ultimatedeck.data.local.entity.DeckUserEntity
import com.alforjadigital.ultimatedeck.data.local.entity.LabelEntity
import com.alforjadigital.ultimatedeck.data.local.entity.LocalIdSequenceEntity
import com.alforjadigital.ultimatedeck.data.local.entity.PendingOperationEntity
import com.alforjadigital.ultimatedeck.data.local.entity.ShownReminderEntity
import com.alforjadigital.ultimatedeck.data.local.entity.StackEntity

/** Local source of truth (SPEC RF-08). Schemas are exported to app/schemas and versioned. */
@Database(
    entities = [
        AccountEntity::class,
        BoardEntity::class,
        StackEntity::class,
        CardEntity::class,
        LabelEntity::class,
        CardLabelCrossRef::class,
        DeckUserEntity::class,
        CardAssigneeCrossRef::class,
        AttachmentEntity::class,
        CardServerSnapshotEntity::class,
        PendingOperationEntity::class,
        LocalIdSequenceEntity::class,
        AccountCredentialsEntity::class,
        BoardMemberCrossRef::class,
        ShownReminderEntity::class
    ],
    version = UltimateDeckDatabase.VERSION,
    exportSchema = true
)
@ColumnTypeConverters(Converters::class)
abstract class UltimateDeckDatabase : RoomDatabase() {
    companion object {
        const val VERSION = 10

        /**
         * Migrations from each released version to the next. There is no destructive fallback:
         * raising [VERSION] requires adding its migration here (checked by DatabaseSchemaTest).
         */
        val MIGRATIONS: Array<Migration> =
            arrayOf(
                Migration1To2,
                Migration2To3,
                Migration3To4,
                Migration4To5,
                Migration5To6,
                Migration6To7,
                Migration7To8,
                Migration8To9,
                Migration9To10
            )
    }

    abstract fun accountDao(): AccountDao

    abstract fun boardDao(): BoardDao

    abstract fun stackDao(): StackDao

    abstract fun cardDao(): CardDao

    abstract fun labelDao(): LabelDao

    abstract fun userDao(): UserDao

    abstract fun attachmentDao(): AttachmentDao

    abstract fun cardLocalEditDao(): CardLocalEditDao

    abstract fun cardSnapshotDao(): CardSnapshotDao

    abstract fun cardDetailDao(): CardDetailDao

    abstract fun boardMemberDao(): BoardMemberDao

    abstract fun reminderDao(): ReminderDao

    abstract fun shownReminderDao(): ShownReminderDao

    abstract fun pendingOperationDao(): PendingOperationDao

    abstract fun pendingOperationRetryDao(): PendingOperationRetryDao

    abstract fun localIdDao(): LocalIdDao

    abstract fun credentialsDao(): CredentialsDao
}
