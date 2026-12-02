package com.akhdan.laporkampus.data

import app.cash.sqldelight.db.SqlDriver

/** Setiap platform membuka SQLite dengan caranya sendiri. commonMain hanya berjanji ada createDriver. */
expect class DriverFactory {
    fun createDriver(): SqlDriver
}
