package OOP3.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import scalafx.stage.Stage

@FXML
class AboutController():
  //MODEL PROPERTY
  //STAGE PROPERTY
  var stage: Option[Stage] = None
  //RETURN PROPERTY
  var okCliked = false
  @FXML
  def handleClose(action: ActionEvent): Unit =
    okCliked = true
    stage.foreach(x => x.close())