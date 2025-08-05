package util

import model.{Ingredient, NutritionInfo, StoreItem}
import java.sql.{Connection, DriverManager, ResultSet}
import scala.collection.mutable.ListBuffer
import java.sql.PreparedStatement

object DatabaseManager {
  private val url = "jdbc:mysql://localhost:3306/OOP"
  private val user = "root"
  private val password = ""

  private var connection: Connection = _

  def connect(): Unit = {
    if (connection == null || connection.isClosed) {
      connection = DriverManager.getConnection(url, user, password)
    }
  }

  def getConnection: Connection = {
    connect()
    connection
  }

  def getAllIngredients(): List[Ingredient] = {
    connect()
    val stmt = getConnection.createStatement()
    val rs = stmt.executeQuery("SELECT * FROM ingredients")

    val ingredients = ListBuffer[Ingredient]()
    while (rs.next()) {
      val ingredient = Ingredient(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getDouble("quantity"),
        rs.getString("unit"),
        rs.getString("expiry_date")
      )
      ingredients += ingredient
    }

    rs.close()
    stmt.close()
    ingredients.toList
  }

  def getNutritionByIngredient(name: String): Option[NutritionInfo] = {
    val query = "SELECT calories, protein, fat, carbs FROM nutrition WHERE ingredient_name = ?"
    val statement: PreparedStatement = connection.prepareStatement(query)
    statement.setString(1, name)
    val resultSet = statement.executeQuery()

    if (resultSet.next()) {
      Some(NutritionInfo(
        resultSet.getDouble("calories"),
        resultSet.getDouble("protein"),
        resultSet.getDouble("fat"),
        resultSet.getDouble("carbs")
      ))
    } else {
      None
    }
  }

  def getAllStoreItems(): Seq[StoreItem] = {
    Seq(
      StoreItem(1, "Apple", 1.2, 50, "Fresh red apples"),
      StoreItem(2, "Banana", 0.8, 100, "Ripe yellow bananas"),
      StoreItem(3, "Carrot", 0.5, 80, "Organic carrots"),
      StoreItem(4, "Broccoli", 1.5, 40, "Green and healthy broccoli"),
      StoreItem(5, "Eggs", 2.5, 30, "Farm fresh eggs, dozen pack")
    )
  }


}
