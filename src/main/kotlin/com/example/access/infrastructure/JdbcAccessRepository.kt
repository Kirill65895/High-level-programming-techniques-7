package com.example.access.infrastructure

import com.example.access.domain.*
import org.springframework.stereotype.Repository
import org.springframework.beans.factory.annotation.Autowired
import java.sql.Connection
import java.sql.SQLException
import javax.sql.DataSource

@Repository
class JdbcAccessRepository @Autowired constructor(private val dataSource: DataSource) : AccessRepository {

    private inline fun <T> withConnection(block: (Connection) -> T): T {
        val connection = try {
            dataSource.connection
        } catch (e: SQLException) {
            throw DatabaseConnectionException(e)
        }
        return connection.use { conn ->
            try {
                block(conn)
            } catch (e: DatabaseConnectionException) {
                throw e
            } catch (e: DatabaseQueryException) {
                throw e
            } catch (e: SQLException) {
                throw DatabaseQueryException(e)
            }
        }
    }

    override fun findUser(login: String): User? = withConnection { connection ->
        connection.prepareStatement(
            "SELECT salt, password_hash FROM app_user WHERE login = ?"
        ).use { statement ->
            statement.setString(1, login)
            statement.executeQuery().use { result ->
                if (result.next()) User(result.getString("salt"), result.getString("password_hash")) else null
            }
        }
    }

    override fun findResourceMaxVolume(resourcePath: String): Int? = withConnection { connection ->
        connection.prepareStatement(
            "SELECT max_volume FROM resource WHERE resource_path = ?"
        ).use { statement ->
            statement.setString(1, resourcePath)
            statement.executeQuery().use { result ->
                if (result.next()) result.getInt("max_volume") else null
            }
        }
    }

    override fun hasPermission(login: String, resourcePath: String, action: Action): Boolean = withConnection { connection ->
        val ancestors = resourcePath.split(".").indices.map { index ->
            resourcePath.split(".").take(index + 1).joinToString(".")
        }
        val placeholders = ancestors.joinToString(",") { "?" }
        val sql = "SELECT 1 FROM permission WHERE login = ? AND action = ? AND resource_path IN ($placeholders) FETCH FIRST 1 ROW ONLY"
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, login)
            statement.setString(2, action.flag)
            ancestors.forEachIndexed { index, path -> statement.setString(index + 3, path) }
            statement.executeQuery().use { it.next() }
        }
    }
}
