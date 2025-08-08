package OOP3.view

import javafx.fxml.FXML
import OOP3.MainApp
import javafx.scene.Scene
import jdk.internal.vm.ThreadContainers.root
import scalafx.stage

class HomePageController {

  @FXML
  def handleOpenInventory(): Unit = {
    MainApp.showInventoryPage()
  }

  @FXML
  def handleOpenNutrition(): Unit = {
    MainApp.showNutritionPage()
  }

  @FXML
  def handleOpenStore(): Unit = {
    MainApp.showStorePage()
  }
}
