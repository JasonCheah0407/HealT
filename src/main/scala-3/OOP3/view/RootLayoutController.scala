package OOP3.view

import javafx.fxml.{FXML, FXMLLoader}
import OOP3.MainApp
import javafx.scene.{Parent, Scene}
import javafx.stage.{Modality, Stage}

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
    try {
      // Load the About.fxml
      val loader = new FXMLLoader(getClass.getResource("About.fxml"))
      val root = loader.load[Parent]()

      // Create a new stage for the popup
      val aboutStage = new Stage()
      aboutStage.setTitle("About")
      aboutStage.initModality(Modality.APPLICATION_MODAL) // blocks other windows until closed
      aboutStage.initOwner(MainApp.stage) // set owner to main stage
      aboutStage.setScene(new Scene(root))

      aboutStage.showAndWait() // show as a modal popup
    } catch {
      case ex: Exception =>
        ex.printStackTrace()
    }
  }

}
