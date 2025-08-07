package view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TextField}
import javafx.stage.Stage
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.net.URI
import java.nio.charset.StandardCharsets
import javafx.fxml.FXMLLoader

import org.json.JSONObject

import scala.util.Try

class NutritionController {

  @FXML private var searchField: TextField = _
  @FXML private var caloriesLabel: Label = _
  @FXML private var proteinLabel: Label = _
  @FXML private var fatLabel: Label = _
  @FXML private var carbsLabel: Label = _

  @FXML
  def handleSearch(): Unit = {
    val query = searchField.getText.trim
    if (query.nonEmpty) {
      fetchNutrition(query)
    }
  }

  def fetchNutrition(food: String): Unit = {
    val apiKey = "3FBEo8KlszbrPOuEAg8JwVxFHNhaHDPp3Q6Jwagn"
    val encodedFood = java.net.URLEncoder.encode(food, StandardCharsets.UTF_8)
    val url = s"https://api.api-ninjas.com/v1/nutrition?query=$encodedFood"

    val client = HttpClient.newHttpClient()
    val request = HttpRequest.newBuilder()
      .uri(URI.create(url))
      .header("X-Api-Key", apiKey)
      .GET()
      .build()

    val response = client.send(request, HttpResponse.BodyHandlers.ofString())
    val responseBody = response.body()

    println(s"API response: $responseBody") // DEBUG output

    if (responseBody.trim.startsWith("[")) {
      val jsonArray = new org.json.JSONArray(responseBody)

      if (jsonArray.length() > 0) {
        val jsonObj = jsonArray.getJSONObject(0)
        caloriesLabel.setText(s"Calories: ${jsonObj.getDouble("calories")} kcal")
        proteinLabel.setText(s"Protein: ${jsonObj.getDouble("protein_g")} g")
        fatLabel.setText(s"Fat: ${jsonObj.getDouble("fat_total_g")} g")
        carbsLabel.setText(s"Carbohydrates: ${jsonObj.getDouble("carbohydrates_total_g")} g")
      } else {
        caloriesLabel.setText("No data found.")
        proteinLabel.setText("")
        fatLabel.setText("")
        carbsLabel.setText("")
      }
    } else {
      // Likely an error JSON object
      caloriesLabel.setText("Error: Invalid API response")
      proteinLabel.setText("")
      fatLabel.setText("")
      carbsLabel.setText("")
    }
  }


  @FXML
  def goHome(): Unit = {
    val stage = searchField.getScene.getWindow.asInstanceOf[Stage]
    val loader = new FXMLLoader(getClass.getResource("/view/HomePage.fxml"))
    val root = loader.load[javafx.scene.Parent]()
    stage.setScene(new javafx.scene.Scene(root))
    stage.setTitle("Home Page")
  }
}
