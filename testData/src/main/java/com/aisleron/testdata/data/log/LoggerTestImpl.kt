/*
 * Copyright (C) 2026 aisleron.com
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.aisleron.testdata.data.log

import com.aisleron.domain.log.Logger

class LoggerTestImpl : Logger {
    private var _logEntries = mutableListOf<LogEntry>()
    val logEntries: List<LogEntry> get() = _logEntries


    override fun d(tag: String, message: String) {
        _logEntries.add(
            LogEntry(
                logType = LogType.DEBUG,
                tag = tag,
                message = message
            )
        )
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        _logEntries.add(
            LogEntry(
                logType = LogType.ERROR,
                tag = tag,
                message = message,
                throwable = throwable
            )
        )
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        _logEntries.add(
            LogEntry(
                logType = LogType.WARN,
                tag = tag,
                message = message,
                throwable = throwable
            )
        )
    }

    enum class LogType {
        ERROR,
        DEBUG,
        WARN
    }

    data class LogEntry(
        val logType: LogType,
        val tag: String = "",
        val message: String = "",
        val throwable: Throwable? = null
    )
}