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

}
