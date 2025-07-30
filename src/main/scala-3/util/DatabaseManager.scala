package util

import model.{Ingredient, NutritionInfo, StoreItem}
import java.sql.{Connection, DriverManager}
import scala.collection.mutable.ListBuffer

object DatabaseManager {

  // Change these to your actual credentials
  private val url = "jdbc:mysql://localhost:3306/OOP?serverTimezone=UTC"
  private val user = "root"
  private val password = "" // Add password if needed

  private val connection: Connection = DriverManager.getConnection(url, user, password)

  def getAllIngredients(): List[Ingredient] = {
    val stmt = connection.createStatement()
    val rs = stmt.executeQuery("SELECT * FROM ingredients")
    val buffer = ListBuffer[Ingredient]()
    while (rs.next()) {
      buffer += Ingredient(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getDouble("quantity"),
        rs.getString("unit"),
        rs.getString("expiry_date")
      )
    }
    buffer.toList
  }

  def getNutritionByIngredient(ingredientName: String): Option[NutritionInfo] = {
    val stmt = connection.prepareStatement(
      """
        |SELECT n.ingredient_id, n.calories, n.protein, n.fat, n.carbs
        |FROM nutrition n
        |JOIN ingredients i ON n.ingredient_id = i.id
        |WHERE i.name = ?
        |""".stripMargin
    )
    stmt.setString(1, ingredientName)
    val rs = stmt.executeQuery()

    if (rs.next()) {
      Some(NutritionInfo(
        rs.getInt("ingredient_id"),
        rs.getDouble("calories"),
        rs.getDouble("protein"),
        rs.getDouble("fat"),
        rs.getDouble("carbs")
      ))
    } else {
      None
    }
  }

  def getAllStoreItems(): List[StoreItem] = {
    val stmt = connection.createStatement()
    val rs = stmt.executeQuery("SELECT * FROM store_items")
    val buffer = ListBuffer[StoreItem]()
    while (rs.next()) {
      buffer += StoreItem(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getDouble("price"),
        rs.getInt("stock"),
        rs.getString("description")
      )
    }
    buffer.toList
  }

  def insertIngredient(name: String, qty: Double, unit: String, expiry: String): Unit = {
    val stmt = connection.prepareStatement(
      "INSERT INTO ingredients (name, quantity, unit, expiry_date) VALUES (?, ?, ?, ?)"
    )
    stmt.setString(1, name)
    stmt.setDouble(2, qty)
    stmt.setString(3, unit)
    stmt.setString(4, expiry)
    stmt.executeUpdate()
  }

  def deleteIngredient(id: Int): Unit = {
    val stmt = connection.prepareStatement("DELETE FROM ingredients WHERE id = ?")
    stmt.setInt(1, id)
    stmt.executeUpdate()
  }

}
