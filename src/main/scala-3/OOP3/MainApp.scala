package OOP3

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes._


object MainApp extends JFXApp3 {

  var rootPane: Option[javafx.scene.layout.BorderPane] = None

  override def start(): Unit = {
    val loader = new FXMLLoader(getClass.getResource("/view/RootLayout.fxml"))
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Some(rootLayout)

    stage = new PrimaryStage() {
      title = "OOP3 App"
      width = 1000
      height = 700
      resizable = true // ✅ safe here, stage is already created
      scene = new Scene(rootLayout)
    }

    showHomePage() // Start on home page
  }

  def showHomePage(): Unit = {
    setCenter("/view/HomePage.fxml")
  }

  def showInventoryPage(): Unit = {
    setCenter("/view/inventory.fxml")
  }

  def showNutritionPage(): Unit = {
    setCenter("/view/Nutrition.fxml")
  }

  def showStorePage(): Unit = {
    setCenter("/view/Store.fxml")
  }

  private def setCenter(resourcePath: String): Unit = {
    val loader = new FXMLLoader(getClass.getResource(resourcePath))
    val page = loader.load[javafx.scene.Parent]() // works with VBox, BorderPane, AnchorPane, etc.
    rootPane.foreach(_.setCenter(page))
    
  }

}
