package OOP3.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import scalafx.stage.Stage

class AboutController {
  var stage: Option[Stage] = None
  var okCliked = false

  @FXML
  def handleClose(action: ActionEvent): Unit = {
    okCliked = true
    stage.foreach(_.close())
  }
}
