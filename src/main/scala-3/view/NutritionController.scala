package view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, Label}
import util.DatabaseManager

class NutritionController {
  @FXML var ingredientChoice: ComboBox[String] = _
  @FXML var caloriesLabel: Label = _

  def onIngredientSelected(): Unit = {
    val selected = ingredientChoice.getValue
    val nutrition = DatabaseManager.getNutritionByIngredient(selected)
    caloriesLabel.setText(nutrition.calories.toString)
  }
}
