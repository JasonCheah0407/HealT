import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control._
import scalafx.scene.layout._
import scalafx.scene.text.Text
import scalafx.collections.ObservableBuffer
import requests._
import ujson._
import javafx.fxml.FXMLLoader
import javafx.scene.Parent

object Main extends JFXApp3 {


  override def start(): Unit = {

    // Dynamic content area
    val contentArea = new StackPane {
      children = Seq(new Text("Welcome to the Nutrition Planner!"))
    }

    // Menu Bar
    val fileMenu = new Menu("File") {
      items = Seq(
        new MenuItem("Save Data"),
        new SeparatorMenuItem(),
        new MenuItem("Exit") {
          onAction = _ => sys.exit(0)
        }
      )
    }

    val profileMenu = new Menu("Profile") {
      items = Seq(
        new MenuItem("Edit Profile") {
          onAction = _ => {
            contentArea.children.clear()
            contentArea.children.add(new Text("Profile form here"))
          }
        }
      )
    }

    val foodsMenu = new Menu("Foods") {
      items = Seq(
        new MenuItem("View Database") {
          onAction = _ => {
            contentArea.children.clear()
            contentArea.children.add(FoodsDatabase.buildPage())
          }
        },
        new MenuItem("Add Food") {
          onAction = _ => {
            contentArea.children.clear()
            contentArea.children.add(new Text("Add food form here"))
          }
        }
      )
    }

    val mealPlanMenu = new Menu("Meal Plan") {
      items = Seq(
        new MenuItem("Weekly Plan") {
          onAction = _ => {
            contentArea.children.clear()
            contentArea.children.add(new Text("Meal plan UI here"))
          }
        },
        new MenuItem("Nutrition Chart") {
          onAction = _ => {
            contentArea.children.clear()
            contentArea.children.add(new Text("Nutrition chart here"))
          }
        }
      )
    }

    val shoppingListMenu = new Menu("Shopping List") {
      items = Seq(
        new MenuItem("View List") {
          onAction = _ => {
            contentArea.children.clear()
            contentArea.children.add(new Text("Shopping list here"))
          }
        },
        new MenuItem("Export") {
          onAction = _ => {
            contentArea.children.clear()
            contentArea.children.add(new Text("Export functionality here"))
          }
        }
      )
    }

    val menuBar = new MenuBar {
      menus = Seq(
        fileMenu,
        profileMenu,
        foodsMenu,
        mealPlanMenu,
        shoppingListMenu
      )
    }

    val rootLayout = new BorderPane {
      top = menuBar
      center = contentArea
    }

    stage = new JFXApp3.PrimaryStage {
      title = "Personalized Nutrition Planner"
      scene = new Scene(800, 600) {
        root = rootLayout
      }
    }

  }
}
