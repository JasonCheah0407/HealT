package OOP3.view

import javafx.fxml.{FXML, FXMLLoader}
import OOP3.MainApp
import OOP3.MainApp.stage
import javafx.scene.{Parent, Scene}
import javafx.stage.{Modality, Stage}
import scalafx.stage.StageIncludes.jfxStage2sfx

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
    val loader = new FXMLLoader(getClass.getResource("/view/About.fxml"))
    val root = loader.load[javafx.scene.layout.AnchorPane]()

    // Create popup stage
    val dialogStage = new Stage()
    dialogStage.setTitle("About")
    dialogStage.initModality(Modality.WINDOW_MODAL)
    dialogStage.initOwner(stage) // make sure `stage` here is your main window's stage

    val scene = new Scene(root)
    dialogStage.setScene(scene)

    // Pass the stage to the AboutController
    val controller = loader.getController[AboutController]()
    controller.stage = Some(dialogStage)

    dialogStage.showAndWait()
  }


}
