import javafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper}
import scalafx.scene.layout.*
import scalafx.scene.control.*
import scalafx.scene.text.Text
import scalafx.geometry.Insets
import scalafx.collections.ObservableBuffer
import scalafx.Includes.*
import scalafx.application.Platform

import scala.concurrent.Future
import scala.concurrent.ExecutionContext.Implicits.global
import ujson.*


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

  def buildPage(): VBox = {
    val tableData = ObservableBuffer[FoodItem]()

    val searchField = new TextField {
      promptText = "Search for food"
      prefWidth = 300
    }

    val searchButton = new Button("Search")
    val statusText = new Text("")

    val foodTable = new TableView[FoodItem](tableData) {
      columns ++= List(
        new TableColumn[FoodItem, String] {
          text = "Food Name"
          cellValueFactory = { cellData =>
            new ReadOnlyStringWrapper(cellData.value.name)
          }
          prefWidth = 250
        },
        new TableColumn[FoodItem, Double] {
          text = "Calories (kcal/100g)"
          cellValueFactory = { cellData =>
            new ReadOnlyObjectWrapper(cellData.value.calories)
          }
          prefWidth = 120
        },
        new TableColumn[FoodItem, Double] {
          text = "Protein (g/100g)"
          cellValueFactory = { cellData =>
            new ReadOnlyObjectWrapper(cellData.value.protein)
          }
          prefWidth = 100
        },
        new TableColumn[FoodItem, Double] {
          text = "Carbs (g/100g)"
          cellValueFactory = { cellData =>
            new ReadOnlyObjectWrapper(cellData.value.carbs)
          }
          prefWidth = 100
        },
        new TableColumn[FoodItem, Double] {
          text = "Fat (g/100g)"
          cellValueFactory = { cellData =>
            new ReadOnlyObjectWrapper(cellData.value.fat)
          }
          prefWidth = 100
        }
      )
    }


    searchButton.onAction = _ => {
      val query = searchField.text.value.trim
      if (query.nonEmpty) {
        tableData.clear()
        statusText.text = "Searching…"

        Future {
          val results = fetchFoods(query)
          Platform.runLater {
            if (results.isEmpty) {
              statusText.text = s"No results found for '$query'."
            } else {
              statusText.text = s"Found ${results.size} result(s) for '$query'."
            }
            tableData ++= results
          }
        }
      }
    }

    val searchBar = new HBox(10, searchField, searchButton) {
      padding = Insets(10)
    }

    val layout = new VBox(10, searchBar, statusText, foodTable) {
      padding = Insets(10)
    }

    layout
  }


}
