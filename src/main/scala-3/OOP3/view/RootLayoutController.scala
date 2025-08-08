package OOP3.view

import javafx.fxml.FXML
import OOP3.MainApp

class RootLayoutController {

  @FXML
  def handleClose(): Unit = {
    System.exit(0)
  }

  @FXML
  def handleHome(): Unit = {
    MainApp.showHomePage()
  }

  @FXML
  def handleAbout(): Unit = {
    println("About dialog here")
    // Optionally: load an About.fxml popup
  }
}
