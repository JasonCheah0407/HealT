package view

import javafx.fxml.FXML
import javafx.scene.control.Button
import javafx.scene.{Parent, Scene}
import javafx.fxml.FXMLLoader
import javafx.stage.Stage

class HomePageController {

  @FXML private var inventoryBtn: Button = _
  @FXML private var nutritionBtn: Button = _
  @FXML private var storeBtn: Button = _

  @FXML def initialize(): Unit = {
    inventoryBtn.setOnAction(_ => loadPage("/view/inventory.fxml", "Ingredient Tracker"))
    nutritionBtn.setOnAction(_ => loadPage("/view/nutrition.fxml", "Nutrition Tracker"))
    storeBtn.setOnAction(_ => loadPage("/view/store.fxml", "Online Store"))
  }

  private def loadPage(fxmlPath: String, title: String): Unit = {
    val stage = inventoryBtn.getScene.getWindow.asInstanceOf[Stage]
    val loader = new FXMLLoader(getClass.getResource(fxmlPath))
    val root: Parent = loader.load()
    stage.setScene(new Scene(root))
    stage.setTitle(title)
  }
  
  
}
