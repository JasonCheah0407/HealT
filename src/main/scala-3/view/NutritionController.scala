package view

import javafx.scene.control.{Button, Label, TextField}
import javafx.scene.input.MouseEvent
import javafx.fxml.FXML
import javafx.stage.Stage
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.fxml.FXMLLoader
import ujson.Value
import scala.util.{Try, Success, Failure}
import requests._
import util.DatabaseManager  // Ensure you have this class managing your SQLite connection

class NutritionController:

  @FXML private var searchField: TextField = _
  @FXML private var caloriesLabel: Label = _
  @FXML private var proteinLabel: Label = _
  @FXML private var fatLabel: Label = _
  @FXML private var carbsLabel: Label = _

  private val apiKey = "KRNpdKiXq0g87BBs8DtyWa2D4ORDn0a2AVHF20n1"
  private val apiUrl = "https://api.api-ninjas.com/v1/nutrition?query="

  @FXML def handleSearch(): Unit =
    val query = searchField.getText.trim.toLowerCase
    

    if query.nonEmpty then
      DatabaseManager.getNutritionByName(query) match
        case Some(data) =>
          displayNutrition(data)

        case None =>
          fetchFromApiAndStore(query)

  private def fetchFromApiAndStore(query: String): Unit =
    Try {
      requests.get(
        url = apiUrl + query,
        headers = Map("X-Api-Key" -> apiKey)
      )
    } match
      case Success(response) if response.statusCode == 200 =>
        val json = ujson.read(response.text())
        if json.arr.nonEmpty then
          val item = json.arr(0)
          val name = item("name").str
          val calories = item("calories").num
          val protein = item("protein_g").num
          val fat = item("fat_total_g").num
          val carbs = item("carbohydrates_total_g").num

          DatabaseManager.insertNutrition(name, calories, protein, fat, carbs)
          displayNutrition((calories, protein, fat, carbs))
        else
          caloriesLabel.setText("No results found.")
      case Failure(e) =>
        caloriesLabel.setText(s"Error: ${e.getMessage}")
      case _ =>
        caloriesLabel.setText("Invalid response from API.")

  private def displayNutrition(data: (Double, Double, Double, Double)): Unit =
    val (calories, protein, fat, carbs) = data
    caloriesLabel.setText(s"Calories: $calories kcal")
    proteinLabel.setText(s"Protein: $protein g")
    fatLabel.setText(s"Fat: $fat g")
    carbsLabel.setText(s"Carbohydrates: $carbs g")

  @FXML def goHome(): Unit =
    val stage = searchField.getScene.getWindow.asInstanceOf[Stage]
    val loader = new FXMLLoader(getClass.getResource("/view/HomePage.fxml"))
    val root = loader.load[Parent]()
    stage.setScene(new Scene(root))
    stage.setTitle("Home Page")

