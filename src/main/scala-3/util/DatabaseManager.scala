package util

import model.Ingredient

import java.sql.DriverManager
import scala.collection.mutable.ListBuffer

object DatabaseManager {
  private val connection = DriverManager.getConnection("jdbc:sqlite:OOP.db")

  def getAllIngredients(): List[Ingredient] = {
    val stmt = connection.createStatement()
    val rs = stmt.executeQuery("SELECT * FROM ingredients")
    val buffer = ListBuffer[Ingredient]()
    while (rs.next()) {
      buffer += Ingredient(rs.getInt("id"), rs.getString("name"), rs.getDouble("quantity"), rs.getString("unit"), rs.getString("expiry_date"))
    }
    buffer.toList
  }

  // Add insert, update, and delete functions
}
