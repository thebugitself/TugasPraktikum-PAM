package com.akhdan.laporkampus.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.akhdan.laporkampus.db.LaporKampusDb

actual class DriverFactory {
    actual fun createDriver(): SqlDriver = NativeSqliteDriver(LaporKampusDb.Schema, "laporkampus.db")
}
