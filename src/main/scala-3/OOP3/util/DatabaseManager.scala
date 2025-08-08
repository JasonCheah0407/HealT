package OOP3.util

import OOP3.model.{Ingredient, NutritionInfo, StoreItem}

import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet}
import scala.collection.mutable.ListBuffer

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

  def getAllStoreItems(): List[StoreItem] = {
    List(
      StoreItem(1, "Bread", 2.50),
      StoreItem(2, "Milk", 3.00),
      StoreItem(3, "Eggs", 4.20),
      StoreItem(4, "Cheese", 5.60),
      StoreItem(5, "Apples", 3.80),
      StoreItem(6, "Bananas", 2.20),
      StoreItem(7, "Oranges", 4.00),
      StoreItem(8, "Chicken Breast", 8.50),
      StoreItem(9, "Beef Steak", 15.00),
      StoreItem(10, "Fish Fillet", 12.00),
      StoreItem(11, "Rice (1kg)", 6.50),
      StoreItem(12, "Pasta", 4.80),
      StoreItem(13, "Tomatoes", 3.20),
      StoreItem(14, "Potatoes", 2.90),
      StoreItem(15, "Onions", 2.50),
      StoreItem(16, "Carrots", 2.30),
      StoreItem(17, "Lettuce", 3.10),
      StoreItem(18, "Cucumber", 2.70),
      StoreItem(19, "Bell Peppers", 4.50),
      StoreItem(20, "Strawberries", 7.80),
      StoreItem(21, "Blueberries", 9.50),
      StoreItem(22, "Yogurt", 5.20),
      StoreItem(23, "Butter", 6.00),
      StoreItem(24, "Cooking Oil", 10.00),
      StoreItem(25, "Sugar (1kg)", 4.00),
      StoreItem(26, "Salt (1kg)", 2.00),
      StoreItem(27, "Flour (1kg)", 3.50),
      StoreItem(28, "Honey", 12.00),
      StoreItem(29, "Jam", 6.80),
      StoreItem(30, "Peanut Butter", 8.00),
      StoreItem(31, "Tea Bags", 5.50),
      StoreItem(32, "Coffee", 15.50),
      StoreItem(33, "Cereal", 9.20),
      StoreItem(34, "Chips", 4.70),
      StoreItem(35, "Chocolate Bar", 3.50)
    )
  }

}



