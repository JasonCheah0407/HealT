import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control._
import scalafx.scene.layout._
import scalafx.scene.text.Text

object Main extends JFXApp3 {

  override def start(): Unit = {
    // Dynamic content area
    val contentArea = new StackPane {
      children = new Text("Welcome to the Nutrition Planner!")
    }