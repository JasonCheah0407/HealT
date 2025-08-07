package view

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.stage.Stage
import javafx.scene.Scene
import javafx.fxml.FXMLLoader
import scalaj.http._
import play.api.libs.json._

class NutritionController {

  @FXML private var searchField: TextField = _
  @FXML private var caloriesLabel: Label = _
  @FXML private var proteinLabel: Label = _
  @FXML private var fatLabel: Label = _
  @FXML private var carbsLabel: Label = _

  val apiKey = "3FBEo8KlszbrPOuEAg8JwVxFHNhaHDPp3Q6Jwagn"

  @FXML def handleSearch(): Unit = {
    val query = searchField.getText.trim
    if (query.nonEmpty) {
      try {
        val response = Http("https://api.api-ninjas.com/v1/nutrition")
          .param("query", query)
          .header("X-Api-Key", apiKey)
          .asString

        if (response.is2xx) {
          val json = Json.parse(response.body)
          if (json.as[JsArray].value.nonEmpty) {
            val item = json(0)
            val calories = (item \ "calories").asOpt[Double].getOrElse(0.0)
            val protein = (item \ "protein_g").asOpt[Double].getOrElse(0.0)
            val fat = (item \ "fat_total_g").asOpt[Double].getOrElse(0.0)
            val carbs = (item \ "carbohydrates_total_g").asOpt[Double].getOrElse(0.0)

            caloriesLabel.setText(s"Calories: $calories kcal")
            proteinLabel.setText(s"Protein: $protein g")
            fatLabel.setText(s"Fat: $fat g")
            carbsLabel.setText(s"Carbohydrates: $carbs g")
          } else {
            caloriesLabel.setText("No results found.")
            proteinLabel.setText("")
            fatLabel.setText("")
            carbsLabel.setText("")
          }
        } else {
          caloriesLabel.setText("Error: Unable to fetch data")
          println(response.body)
        }
      } catch {
        case e: Exception =>
          caloriesLabel.setText("Error: Something went wrong")
          e.printStackTrace()
      }
    }
  }

  @FXML def goHome(): Unit = {
    val stage = searchField.getScene.getWindow.asInstanceOf[Stage]
    val loader = new FXMLLoader(getClass.getResource("/view/HomePage.fxml"))
    val root = loader.load[javafx.scene.Parent]()
    stage.setScene(new Scene(root))
    stage.setTitle("Home Page")
  }
}
