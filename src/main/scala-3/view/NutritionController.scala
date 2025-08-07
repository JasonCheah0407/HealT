package view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, Label}
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.stage.Stage
import javafx.fxml.FXMLLoader

class NutritionController {

  @FXML private var ingredientChoice: ComboBox[String] = _
  @FXML private var caloriesLabel: Label = _
  @FXML private var proteinLabel: Label = _
  @FXML private var fatLabel: Label = _
  @FXML private var carbsLabel: Label = _

  // Called when a user selects an ingredient
  @FXML def onIngredientSelected(): Unit = {
    val selected = ingredientChoice.getValue
    if (selected != null) {
      // Dummy example – replace with actual data fetching logic
      caloriesLabel.setText("Calories: 100")
      proteinLabel.setText("Protein: 5g")
      fatLabel.setText("Fat: 3g")
      carbsLabel.setText("Carbs: 20g")
    }
  }

  // Home button function
  @FXML def goHome(): Unit = {
    val stage = ingredientChoice.getScene.getWindow.asInstanceOf[Stage]
    val loader = new FXMLLoader(getClass.getResource("/view/HomePage.fxml"))
    val root: Parent = loader.load()
    stage.setScene(new Scene(root))
    stage.setTitle("Home Page")
  }
}
