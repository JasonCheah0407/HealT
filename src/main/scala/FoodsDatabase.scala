import javafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper}

import scalafx.Includes.*


case class FoodItem(
  name: String,
  calories: Double,
  protein: Double,
  carbs: Double,
  fat: Double
  )

object FoodsDatabase {
  val apiKey = "3FBEo8KlszbrPOuEAg8JwVxFHNhaHDPp3Q6Jwagn"

  def fetchFoods(query: String): Seq[FoodItem] = try {
    val url =
      s"https://api.nal.usda.gov/fdc/v1/foods/search?query=$query&api_key=$apiKey"

    val response = requests.get(url, connectTimeout = 10000, readTimeout = 10000)

    if (response.statusCode != 200) {
      println(s"Error: ${response.statusCode}")
      return Seq.empty
    }

    val data = ujson.read(response.text())

    val foods: ujson.Arr = data("foods").arr

    val results: Seq[FoodItem] = foods.value.take(20).map { food =>
      val name = food("description").str

      def getNutrient(nutrientName: String): Double = {
        food("foodNutrients").arr.value
          .find(n => n("nutrientName").str.toLowerCase.contains(nutrientName))
          .map(n => n("value").num)
          .getOrElse(0.0)
      }

      FoodItem(
        name = name,
        calories = getNutrient("energy"),
        protein = getNutrient("protein"),
        carbs = getNutrient("carbohydrate"),
        fat = getNutrient("fat")
      )
    }.toSeq


    results // 🔷 THIS needs to be the last line so it is returned!

  } catch {
    case e: Exception =>
      println(s"Exception: ${e.getMessage}")
      Seq.empty
  }

}
