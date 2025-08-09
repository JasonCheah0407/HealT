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
      StoreItem("Apple (1 kg)", 26.00, "image/apple.jpg"),
      StoreItem("Banana (1 dozen)", 24.50, "image/banana.jpg"),
      StoreItem("Orange (1 kg)", 25.00, "image/orange.jpg"),
      StoreItem("Milk (1 liter)", 23.80, "image/milk.jpg"),
      StoreItem("Bread (500g loaf)", 12.80, "image/bread.jpg"),
      StoreItem("Eggs (12 pcs)", 15.50, "image/eggs.jpg"),
      StoreItem("Cheese (200g)", 37.20, "image/cheese.jpg"),
      StoreItem("Butter (250g)", 36.00, "image/butter.jpg"),
      StoreItem("Chicken Breast (1 kg)", 22.50, "image/chicken_breast.jpg"),
      StoreItem("Rice (5 kg)", 15.00, "image/rice.jpg"),
      StoreItem("Orange Juice (1 liter)", 24.00, "image/orange_juice.jpg"),
      StoreItem("Yogurt (150g)", 10.50, "image/yogurt.jpg"),
      StoreItem("Tomatoes (1 kg)", 23.50, "image/tomatoes.jpg"),
      StoreItem("Potatoes (2 kg)", 24.00, "image/potatoes.jpg"),
      StoreItem("Carrots (1 kg)", 23.20, "image/carrots.jpg"),
      StoreItem("Onions (1 kg)", 12.80, "image/onions.jpg"),
      StoreItem("Garlic (100g)", 10.80, "image/garlic.jpg"),
      StoreItem("Lettuce (1 head)", 12.00, "image/lettuce.jpg"),
      StoreItem("Cucumber (1 kg)", 13.00, "image/cucumber.jpg"),
      StoreItem("Bell Peppers (1 kg)", 16.00, "image/bell_peppers.jpg"),
      StoreItem("Salmon Fillet (500g)", 58.00, "image/salmon.jpg"),
      StoreItem("Pasta (500g)", 23.50, "image/pasta.jpg"),
      StoreItem("Tomato Sauce (500ml)", 12.50, "image/tomato_sauce.jpg"),
      StoreItem("Olive Oil (1 liter)", 45.00, "image/olive_oil.jpg"),
      StoreItem("Coffee (250g)", 12.00, "image/coffee.jpg"),
      StoreItem("Tea Bags (50 pcs)", 7.00, "image/tea.jpg"),
      StoreItem("Sugar (1 kg)", 13.20, "image/sugar.jpg"),
      StoreItem("Salt (500g)", 12.50, "image/salt.jpg"),
      StoreItem("Flour (1 kg)", 13.80, "image/flour.jpg"),
      StoreItem("Chocolate (100g)", 14.00, "image/chocolate.jpg")
    )
  }


}



