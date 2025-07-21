import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.{Button, Label, TextField}
import scalafx.scene.layout.{VBox}

object Main extends JFXApp3 {
  override def start(): Unit = {
    stage = new JFXApp3.PrimaryStage {
      title = "Nutrition Planner"
      scene = new Scene(400, 300) {
        val label = new Label("Enter your name:")
        val textField = new TextField()
        val button = new Button("Submit")

        button.onAction = _ => {
          label.text = s"Hello, ${textField.text.value}!"
        }

        root = new VBox(10, label, textField, button)
      }
    }
  }
}
