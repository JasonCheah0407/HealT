package util

import model.{Ingredient, NutritionInfo, StoreItem}
import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet}
import scala.collection.mutable.ListBuffer

object DatabaseManager {
  private val url = "jdbc:sqlite:inventory.db"

  private var connection: Connection = _

  def connect(): Unit = {
    if (connection == null || connection.isClosed) {
      connection = DriverManager.getConnection(url)
      initializeSchema()
    }
  }

  def getConnection: Connection = {
    connect()
    connection
  }

  private def initializeSchema(): Unit = {
    val stmt = connection.createStatement()

    // Create ingredients table if not exists
    stmt.executeUpdate(
      """CREATE TABLE IF NOT EXISTS ingredients (
        | id INTEGER PRIMARY KEY AUTOINCREMENT,
        | name TEXT NOT NULL,
        | quantity REAL NOT NULL,
        | unit TEXT NOT NULL,
        | expiry_date TEXT NOT NULL
        |)""".stripMargin
    )

    // Create nutrition table if not exists (if you use it elsewhere)
    stmt.executeUpdate(
      """CREATE TABLE IF NOT EXISTS nutrition (
        | ingredient_name TEXT PRIMARY KEY,
        | calories REAL,
        | protein REAL,
        | fat REAL,
        | carbs REAL
        |)""".stripMargin
    )

    stmt.close()
  }

  def getAllIngredients(): List[Ingredient] = {
    connect()
    val stmt = connection.createStatement()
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
    val statement: PreparedStatement = getConnection.prepareStatement(query)
    statement.setString(1, name)
    val resultSet = statement.executeQuery()

    val result =
      if (resultSet.next()) {
        Some(NutritionInfo(
          resultSet.getDouble("calories"),
          resultSet.getDouble("protein"),
          resultSet.getDouble("fat"),
          resultSet.getDouble("carbs")
        ))
      } else None

    resultSet.close()
    statement.close()
    result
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
