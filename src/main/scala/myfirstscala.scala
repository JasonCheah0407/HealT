import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.{Label, Tab, TabPane}
import scalafx.scene.layout.{VBox}

object Main extends JFXApp3 {

  override def start(): Unit = {

    // Define the Profile Tab
    val profileTab = new Tab {
      text = "Profile"
      content = new VBox {
        children = Seq(
          new Label("Profile content here")
        )
      }
    }

    // Define the Meal Plan Tab
    val mealPlanTab = new Tab {
      text = "Meal Plan"
      content = new VBox {
        children = Seq(
          new Label("Meal Plan content here")
        )
      }
    }

    // Define the Shopping List Tab
    val shoppingListTab = new Tab {
      text = "Shopping List"
      content = new VBox {
        children = Seq(
          new Label("Shopping List content here")
        )
      }
    }


    // Create TabPane and add tabs
    val tabPane = new TabPane {
      tabs ++= Seq(profileTab, mealPlanTab, shoppingListTab)
    }

    // Set up the stage and scene
    stage = new JFXApp3.PrimaryStage {
      title = "Nutrition Planner"
      scene = new Scene(600, 400) {
        root = tabPane
      }
    }
  }
}
