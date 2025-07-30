// src/main/scala/Main.scala
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.Parent
import javafx.fxml.FXMLLoader
import java.net.URL
import scalafx.Includes._

object Main extends JFXApp3 {

  def loadFXML(name: String): scalafx.scene.Parent = {
    val resource: URL = getClass.getResource(s"/view/$name.fxml")
    if (resource == null) {
      throw new RuntimeException(s"❌ FXML file not found: $name.fxml")
    }
    new scalafx.scene.layout.AnchorPane(FXMLLoader.load(resource).asInstanceOf[javafx.scene.layout.AnchorPane])
  }


  override def start(): Unit = {
    stage = new JFXApp3.PrimaryStage {
      title = "Nutrition Planner"
      scene = new Scene(800, 600) {
        root = loadFXML("WelcomeScreen")
      }
    }
  }
}
