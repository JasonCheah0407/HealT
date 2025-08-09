package OOP3.util

import OOP3.model.{Ingredient, NutritionInfo, StoreItem}

import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet}
import scala.collection.mutable.ListBuffer
import OOP3.model.StoreItem


object DatabaseManager {
  private val url = "jdbc:sqlite:OOP.db"
  private var connection: Connection = _

  // Connect and initialize schema
  def connect(): Unit = {
    if (connection == null || connection.isClosed) {
      connection = DriverManager.getConnection(url)
      initializeSchema()
    }
  }

  // Use the existing connection (connect() must be called first!)
  def getConnection(): Connection = {
    if (connection == null || connection.isClosed) {
      connect()
    }
    connection
  }

  private def initializeSchema(): Unit = {
    val stmt = connection.createStatement()

    // Create ingredients table
    stmt.executeUpdate(
      """CREATE TABLE IF NOT EXISTS ingredients (
        | id INTEGER PRIMARY KEY AUTOINCREMENT,
        | name TEXT NOT NULL,
        | quantity REAL NOT NULL,
        | unit TEXT NOT NULL,
        | expiry_date TEXT NOT NULL
        |)""".stripMargin
    )

    // Create nutrition table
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
    val statement: PreparedStatement = getConnection().prepareStatement(query)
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
  
  def getNutritionByName(name: String): Option[(Double, Double, Double, Double)] = {
    val stmt = getConnection().prepareStatement("SELECT calories, protein, fat, carbs FROM nutrition WHERE LOWER(ingredient_name) = ?")
    stmt.setString(1, name.toLowerCase)
    val rs = stmt.executeQuery()
    val result =
      if (rs.next()) {
        Some((
          rs.getDouble("calories"),
          rs.getDouble("protein"),
          rs.getDouble("fat"),
          rs.getDouble("carbs")
        ))
      } else None

    rs.close()
    stmt.close()
    result
  }

  def insertNutrition(name: String, calories: Double, protein: Double, fat: Double, carbs: Double): Unit = {
    val stmt = getConnection().prepareStatement(
      "INSERT OR REPLACE INTO nutrition (ingredient_name, calories, protein, fat, carbs) VALUES (?, ?, ?, ?, ?)"
    )
    stmt.setString(1, name)
    stmt.setDouble(2, calories)
    stmt.setDouble(3, protein)
    stmt.setDouble(4, fat)
    stmt.setDouble(5, carbs)
    stmt.executeUpdate()
    stmt.close()
  }

  def getAllStoreItems(): Seq[StoreItem] = {
    Seq(
      StoreItem("Apple",  1.50, "image/app_icon.jpg"),
      StoreItem("Banana",  1.20, "image/app_icon.jpg"),
      StoreItem("Orange",  1.80, "image/app_icon.jpg"),
      StoreItem("Milk",  3.50, "image/app_icon.jpg"),
      StoreItem("Bread",  2.50, "image/app_icon.jpg"),
      StoreItem("Eggs",  4.00, "image/app_icon.jpg")
    )
  }


}



