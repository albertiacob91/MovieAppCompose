package com.example.movieappcompose2.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.movieappcompose2.data.local.dao.MovieDao
import com.example.movieappcompose2.data.local.dao.SearchQueryDao
import com.example.movieappcompose2.data.local.entity.MovieEntity
import com.example.movieappcompose2.data.local.entity.SearchQueryEntity

@Database(
    entities = [MovieEntity::class, SearchQueryEntity::class],
    version = 8,
    exportSchema = true
)
abstract class MovieDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun searchDao(): SearchQueryDao
}

val MIGRATION_1_2 = object : Migration(1, 2) { /* igual que tenías */
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE movies ADD COLUMN voteAverage REAL NOT NULL DEFAULT 0.0")
        db.execSQL("ALTER TABLE movies ADD COLUMN runtimeMinutes INTEGER")
    }
}
val MIGRATION_2_3 = object : Migration(2, 3) { /* ... */
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE movies ADD COLUMN genresCsv TEXT")
    }
}
val MIGRATION_3_4 = object : Migration(3, 4) { /* ... */
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS search_queries (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                query TEXT NOT NULL,
                lastUsedTs INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_search_queries_query ON search_queries(query)")
    }
}
val MIGRATION_4_5 = object : Migration(4, 5) { /* ... */
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_movies_fav_title ON movies(isFavorite, title)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_movies_lastOpened ON movies(lastOpened)")
    }
}
val MIGRATION_5_6 = object : Migration(5, 6) { /* ... */
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE movies ADD COLUMN pageNumber INTEGER")
    }
}
val MIGRATION_6_7 = object : Migration(6, 7) { /* ... */
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE movies ADD COLUMN pageScope TEXT")
        db.execSQL("ALTER TABLE movies ADD COLUMN pageScopeKey TEXT")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_movies_scope_page ON movies(pageScope, pageScopeKey, pageNumber)")
    }
}

// 🆕 NUEVA migración
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE movies ADD COLUMN ordinalInScope INTEGER")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_movies_scope_ordinal ON movies(pageScope, pageScopeKey, ordinalInScope)")
    }
}
