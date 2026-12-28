package OOP3

import requests.*
import ujson.*

import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet, Statement}



object ApiToDb {
val apiKey: String = sys.env.getOrElse("FDC_API_KEY",
  sys.error("Set the FDC_API_KEY environment variable. Free key: https://fdc.nal.usda.gov/api-key-signup"))


  def main(args: Array[String]): Unit = {
    val query = "ball"
    val topResults = 20

    val conn = DriverManager.getConnection("jdbc:sqlite:OOP.db")
    createTables(conn)

    val foodItems = searchFoods(query, topResults).toSeq

    foodItems.foreach { food =>
      if (!foodExists(conn, food.fdcId)) {
        val foodId = insertFood(conn, food)
        insertNutrients(conn, foodId, food.fdcId)
      } else {
        println(s"Skipping existing food: ${food.description}")
      }
    }

    conn.close()
  }

  case class FoodItem(fdcId: Int, description: String, brandName: String, foodCategory: String)

  def searchFoods(query: String, limit: Int): Seq[FoodItem] = {
    val url = s"https://api.nal.usda.gov/fdc/v1/foods/search?query=${query}&pageSize=${limit}&api_key=${apiKey}"
    val res = requests.get(url)
    val json = ujson.read(res.text())

    json("foods").arr.map { food =>
      FoodItem(
        fdcId = food("fdcId").num.toInt,
        description = food("description").str,
        brandName = food.obj.get("brandName").map(_.str).getOrElse(""),
        foodCategory = food.obj.get("foodCategory").map(_.str).getOrElse("")
      )
    }.toSeq
  }

  def insertFood(conn: Connection, food: FoodItem): Int = {
    val stmt = conn.prepareStatement(
      "INSERT INTO food_items (fdc_id, description, brand_name, food_category) VALUES (?, ?, ?, ?)",
      Statement.RETURN_GENERATED_KEYS
    )

    stmt.setInt(1, food.fdcId)
    stmt.setString(2, food.description)
    stmt.setString(3, food.brandName)
    stmt.setString(4, food.foodCategory)
    stmt.executeUpdate()

    val keys = stmt.getGeneratedKeys
    keys.next()
    val id = keys.getInt(1)
    stmt.close()
    println(s"Inserted food: ${food.description}")
    id
  }

  def foodExists(conn: Connection, fdcId: Int): Boolean = {
    val stmt = conn.prepareStatement("SELECT 1 FROM food_items WHERE fdc_id = ?")
    stmt.setInt(1, fdcId)
    val rs = stmt.executeQuery()
    val exists = rs.next()
    stmt.close()
    exists
  }

  def insertNutrients(conn: Connection, foodId: Int, fdcId: Int): Unit = {
    val url = s"https://api.nal.usda.gov/fdc/v1/food/${fdcId}?api_key=${apiKey}"
    val res = requests.get(url)
    val json = ujson.read(res.text())
    val nutrients = json("foodNutrients").arr

    val stmt = conn.prepareStatement(
      "INSERT INTO nutrients (food_id, name, value, unit) VALUES (?, ?, ?, ?)"
    )

    for (n <- nutrients) {
      val nutrientObj = n.obj.get("nutrient").map(_.obj)
      val name = nutrientObj.flatMap(_.get("name")).map(_.str)
        .orElse(n.obj.get("nutrientName").map(_.str))
        .getOrElse("")

      val value = n.obj.get("amount")
        .orElse(n.obj.get("value"))
        .map(_.num).getOrElse(0.0)

      val unit = nutrientObj.flatMap(_.get("unitName")).map(_.str)
        .orElse(n.obj.get("unitName").map(_.str))
        .getOrElse("")

      stmt.setInt(1, foodId)
      stmt.setString(2, name)
      stmt.setDouble(3, value)
      stmt.setString(4, unit)
      stmt.addBatch()
    }

    stmt.executeBatch()
    stmt.close()
    println(s"Inserted nutrients for food ID $fdcId")
  }


  def createTables(conn: Connection): Unit = {
    val foodTable =
      """
        |CREATE TABLE IF NOT EXISTS food_items (
        |  id INTEGER PRIMARY KEY AUTOINCREMENT,
        |  fdc_id INTEGER UNIQUE,
        |  description TEXT,
        |  brand_name TEXT,
        |  food_category TEXT
        |);
        |""".stripMargin

    val nutrientsTable =
      """
        |CREATE TABLE IF NOT EXISTS nutrients (
        |  id INTEGER PRIMARY KEY AUTOINCREMENT,
        |  food_id INTEGER,
        |  name TEXT,
        |  value REAL,
        |  unit TEXT,
        |  FOREIGN KEY (food_id) REFERENCES food_items(id)
        |);
        |""".stripMargin

    val stmt = conn.createStatement()
    stmt.execute(foodTable)
    stmt.execute(nutrientsTable)
    stmt.close()
  }
}
