package view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, Label}
import javafx.stage.Stage
import javafx.scene.Scene
import javafx.fxml.FXMLLoader
import util.DatabaseManager

class NutritionController {

  @FXML private var ingredientChoice: ComboBox[String] = _
  @FXML private var caloriesLabel: Label = _
  @FXML private var proteinLabel: Label = _
  @FXML private var fatLabel: Label = _
  @FXML private var carbsLabel: Label = _

  @FXML def initialize(): Unit = {
    // Get list of ingredient names as plain Strings
    val ingredients = DatabaseManager.getAllIngredients().map(_.name.get())
    ingredientChoice.getItems.addAll(ingredients: _*)
  }

  @FXML def onIngredientSelected(): Unit = {
    val name = ingredientChoice.getValue
    val infoOpt = DatabaseManager.getNutritionByIngredient(name)

    // FIXED: Only use `info` inside the Some(info) block
    infoOpt match {
      case Some(info) =>
        caloriesLabel.setText(s"${info.calories} kcal")
        proteinLabel.setText(s"${info.protein} g")
        fatLabel.setText(s"${info.fat} g")
        carbsLabel.setText(s"${info.carbs} g")
      case None =>
        caloriesLabel.setText("N/A")
        proteinLabel.setText("N/A")
        fatLabel.setText("N/A")
        carbsLabel.setText("N/A")
    }
  }

  @FXML def goHome(): Unit = {
    val stage = ingredientChoice.getScene.getWindow.asInstanceOf[Stage]
    val root = FXMLLoader.load(getClass.getResource("/view/HomePage.fxml"))
    stage.setScene(new Scene(root))
  }
}
