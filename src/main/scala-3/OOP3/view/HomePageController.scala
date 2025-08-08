package OOP3.view

import javafx.fxml.FXML
import OOP3.MainApp
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.media.AudioClip
import jdk.internal.vm.ThreadContainers.root
import scalafx.stage

class HomePageController {

  val clickSound: AudioClip = new AudioClip(getClass.getResource("/audio/click.mp3").toString)
  
  @FXML
  def handleOpenInventory(): Unit = {
    clickSound.play()
    MainApp.showInventoryPage()
  }

  @FXML
  def handleOpenNutrition(): Unit = {
    clickSound.play()
    MainApp.showNutritionPage()
  }

  @FXML
  def handleOpenStore(): Unit = {
    clickSound.play()
    MainApp.showStorePage()
  }
}
