import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.scene.Scene

case object MainApp extends JFXApp3 {
  override def start(): Unit = {
    val root = FXMLLoader.load(getClass.getResource("/view/HomePage.fxml"))
    stage = new JFXApp3.PrimaryStage {
      title = "Smart Kitchen Home"
      scene = new Scene(root)
    }
  }
}

