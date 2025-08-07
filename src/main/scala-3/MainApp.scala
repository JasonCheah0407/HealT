import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.Includes._
import javafx.fxml.FXMLLoader
import javafx.scene.Parent

object MainApp extends JFXApp3 {

  override def start(): Unit = {
    val root: Parent = FXMLLoader.load(getClass.getResource("view/HomePage.fxml"))
    stage = new JFXApp3.PrimaryStage {
      title = "Care4Nutrition"
      scene = new Scene(root)
      
    }
  }
}
